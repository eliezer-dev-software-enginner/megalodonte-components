package megalodonte.components;

import javafx.scene.control.Label;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import megalodonte.base.components.Component;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Local image preview with a centered 16:9 viewport.
 * <p>
 * The root is a dark {@link Pane} that keeps a black 16:9 frame centered and
 * as large as fits (letterboxing the rest). Inside the frame the image is
 * scaled to fit with its aspect ratio, a placeholder text is shown while there
 * is no image, and a transparent canvas on top draws particle effects. The
 * frame is clipped, so zoom and shake effects never paint outside it. The
 * visual effects reproduce, in the preview, what the video exporter renders,
 * using the exporter's 1920 x 1080 reference resolution scaled to the frame.
 * Use it on the JavaFX Application Thread.
 * </p>
 */
public final class ImagePreview extends Component implements AutoCloseable {
    private final ImageView image = new ImageView();
    private final Canvas particles = new Canvas();
    private final Label placeholder = new Label("Selecione uma cena e importe uma imagem");
    private final StackPane frame = new StackPane(image, placeholder, particles);
    private final Rectangle viewportClip = new Rectangle();

    /**
     * Creates an empty preview with its placeholder text.
     * <p>
     * Image fit size, canvas size and clip are bound to the frame size, and the
     * effects are repainted whenever the canvas is resized.
     * </p>
     */
    public ImagePreview() {
        super(new Pane() {
            /**
             * Places the unmanaged frame as the largest centered 16:9 box. Example:
             * a 1000 x 400 pane gives min(1000, 400 * 16 / 9 = 711.1) = 711.1 px
             * wide, 711.1 * 9 / 16 = 400 px tall, offset (1000 - 711.1) / 2 = 144.4
             * px from the left and 0 px from the top.
             */
            @Override protected void layoutChildren() {
                super.layoutChildren();
                StackPane frame = (StackPane) getChildren().getFirst();
                double width = Math.min(getWidth(), getHeight() * 16.0 / 9);
                double height = width * 9 / 16;
                frame.resizeRelocate((getWidth()-width)/2, (getHeight()-height)/2, width, height);
            }
        });
        Pane pane = (Pane) node;
        frame.setId("videoFrame"); frame.setManaged(false);
        frame.setClip(viewportClip);
        viewportClip.widthProperty().bind(frame.widthProperty());
        viewportClip.heightProperty().bind(frame.heightProperty());
        frame.setStyle("-fx-background-color: #000000;");
        pane.setStyle("-fx-background-color: #151b28; -fx-background-radius: 8;");
        pane.getChildren().add(frame);
        placeholder.setStyle("-fx-text-fill: #c9d4e6;");
        image.setPreserveRatio(true);
        image.fitWidthProperty().bind(frame.widthProperty());
        image.fitHeightProperty().bind(frame.heightProperty());
        particles.widthProperty().bind(frame.widthProperty());
        particles.heightProperty().bind(frame.heightProperty());
        particles.setMouseTransparent(true);
        particles.widthProperty().addListener((observable, before, after) -> paintParticles());
        particles.heightProperty().addListener((observable, before, after) -> paintParticles());
    }

    /**
     * Shows a local image file, or the placeholder when it cannot be loaded.
     * <p>
     * The file is decoded synchronously, downscaled to fit 1600 x 900 px with
     * its aspect ratio and smoothing, which bounds memory for large photos.
     * Current effect settings are not repainted; call
     * {@link #setVisualEffect(String, int, double, double)} again if needed.
     * </p>
     *
     * @param source file-system path; {@code null}, blank, a missing file or an
     *               undecodable image clears the preview
     */
    public void setSource(String source) {
        var loaded = LocalImages.load(source, 1600, 900);
        image.setImage(loaded);
        placeholder.setVisible(loaded == null);
    }

    /** Current effect name: {@code "shake"}, {@code "smooth"}, {@code "particles"}, or anything else for none. */
    private String visualEffect = "";
    /** Index of the scene being previewed; seeds the particle layout. */
    private int sceneIndex;
    /** Seconds since the start of the scene; drives the animation. */
    private double sceneTime;
    /** Effect intensity multiplier, from 0.25 to 3. */
    private double visualEffectStrength = 1.0;

    /**
     * Draw the same sparse, deterministic drifting-light cue used by the exporter.
     * Uses the normal strength (1.0).
     *
     * @param effect     {@code "shake"}, {@code "smooth"}, {@code "particles"}, or
     *                   {@code null}/anything else to remove effects
     * @param sceneIndex index of the scene in the sequence
     * @param sceneTime  seconds since the scene started; negative values count as 0
     */
    public void setVisualEffect(String effect, int sceneIndex, double sceneTime) {
        setVisualEffect(effect,sceneIndex,sceneTime,1.0);
    }

    /**
     * Sets the effect shown for a moment of a scene and repaints it.
     * <p>
     * Call it for each preview frame (for example from a playback timer) with
     * the current scene time; the result depends only on the arguments, so the
     * same time always looks the same. The effect, scene and time are stored
     * before the strength is validated, so an invalid strength still changes them.
     * </p>
     *
     * @param effect     {@code "shake"}, {@code "smooth"}, {@code "particles"}, or
     *                   {@code null}/anything else to remove effects
     * @param sceneIndex index of the scene in the sequence
     * @param sceneTime  seconds since the scene started; negative values count as 0
     * @param strength   intensity multiplier from 0.25 to 3 (1 is normal)
     * @throws IllegalArgumentException when {@code strength} is outside 0.25..3 or not finite
     */
    public void setVisualEffect(String effect, int sceneIndex, double sceneTime, double strength) {
        this.visualEffect = effect == null ? "" : effect;
        this.sceneIndex = sceneIndex;
        this.sceneTime = Math.max(0, sceneTime);
        if(!Double.isFinite(strength) || strength<.25 || strength>3)
            throw new IllegalArgumentException("Intensidade visual deve ficar entre 0,25 e 3.");
        this.visualEffectStrength = strength;
        paintParticles();
    }

    /**
     * Applies the current effect.
     * <p>
     * <b>smooth</b> (slow push-in): {@code progress = (1 - cos(0.22 t)) / 2}
     * eases from 0 to 1 and back over about 28.6 s ({@code 2 pi / 0.22}); the
     * image zooms up to 3% times the strength and drifts by a fraction of a
     * percent. <b>shake</b>: {@code t * 30} is the frame number at 30 fps; the
     * image is enlarged by 1.8% times the strength so its edges stay hidden
     * while it is offset by up to 1/240 of the frame size (8 px on a 1920 px
     * frame) along two sine waves. Both need an image; otherwise the image
     * transform is reset.
     * </p>
     * <p>
     * <b>particles</b>: the canvas is cleared and {@code round(26 * strength)}
     * (at least 1) warm-white dots are drawn. Positions come from a
     * {@link java.util.Random} seeded with the scene index, so every repaint and
     * the exporter produce the same layout. Coordinates are generated in the
     * 1920 x 1080 reference frame and scaled to the canvas. Scene 0 starts
     * the particles in the left and right 480 px bands (alternating), leaving
     * the center clear at the beginning of the first scene. Each dot drifts right and up at 8 to 27 reference px per second
     * and wraps around the frame; its diameter is 14 to 24 reference px,
     * at least 2 px on screen.
     * </p>
     */
    private void paintParticles() {
        double width=particles.getWidth(), height=particles.getHeight();
        if((visualEffect.equals("shake") || visualEffect.equals("smooth")) && image.getImage()!=null) {
            double frame=sceneTime*30; // frame number at the exporter's 30 fps
            if(visualEffect.equals("smooth")) {
                double progress=(1-Math.cos(sceneTime*.22))/2;
                image.setScaleX(1+.03*visualEffectStrength*progress);
                image.setScaleY(1+.03*visualEffectStrength*progress);
                image.setTranslateX(Math.sin(sceneTime*.18)*width*.003*visualEffectStrength*progress);
                image.setTranslateY((Math.cos(sceneTime*.15)-1)*height*.0015*visualEffectStrength*progress);
            } else {
                image.setScaleX(1+.018*visualEffectStrength);image.setScaleY(1+.018*visualEffectStrength);
                image.setTranslateX(Math.sin(frame*.31)*width/240*visualEffectStrength);
                image.setTranslateY(Math.cos(frame*.27)*height/240*visualEffectStrength);
            }
        } else {
            image.setScaleX(1);image.setScaleY(1);image.setTranslateX(0);image.setTranslateY(0);
        }
        var graphics=particles.getGraphicsContext2D();graphics.clearRect(0,0,width,height);
        if(!visualEffect.equals("particles") || width<=0 || height<=0 || image.getImage()==null) return;
        var random=new java.util.Random(0x5eedL+sceneIndex);
        for(int i=0;i<Math.max(1,Math.round(26*visualEffectStrength));i++) {
            double x=sceneIndex==0 ? (i%2==0 ? random.nextInt(480) : 1440+random.nextInt(480)) : random.nextInt(1920);
            double y=random.nextInt(1080),speed=8+random.nextInt(20),size=14+random.nextInt(11);
            // Drift right, wrapping at 1920, then scale to the canvas width.
            x=(x+speed*sceneTime)%1920*width/1920;
            // Drift up; Java's % keeps the sign, so adding 1080 before the second %
            // maps e.g. -30 to 1050 and keeps y inside [0, 1080).
            y=(((y-speed*sceneTime)%1080+1080)%1080)*height/1080;
            // Used as the oval's width and height, so it is the diameter in px.
            double radius=Math.max(2,size*width/1920);
            graphics.setFill(Color.rgb(255,244,220,.68));
            graphics.fillOval(x,y,radius,radius);
        }
    }

    /**
     * Returns the current frame's width divided by its height; about 16/9 once laid out.
     *
     * @return the aspect ratio, or NaN before the first layout (0 / 0)
     */
    public double viewportAspectRatio() { return frame.getWidth() / frame.getHeight(); }

    /**
     * Tells whether a source was loaded successfully.
     *
     * @return {@code true} when an image is shown, {@code false} when the placeholder is
     */
    public boolean hasImage() { return image.getImage() != null; }

    /**
     * Unbinds the image, canvas and clip from the frame size and drops the
     * image so it can be garbage collected. The preview is not meant to be
     * shown again afterwards.
     */
    @Override public void close() {
        image.fitWidthProperty().unbind();
        image.fitHeightProperty().unbind();
        particles.widthProperty().unbind();particles.heightProperty().unbind();
        viewportClip.widthProperty().unbind();viewportClip.heightProperty().unbind();
        image.setImage(null);
    }
}
