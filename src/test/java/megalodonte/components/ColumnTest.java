package megalodonte.components;


import javafx.scene.Node;
import javafx.scene.layout.VBox;
import megalodonte.base.state.ForEachState;
import megalodonte.base.state.ReadableState;
import megalodonte.components.layout_components.Column;
import megalodonte.props.ColumnProps;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ColumnTest {
    
    @Test
    void testEmptyColumnCreation() {
        Column column = new Column();
        
        assertNotNull(column);
    }
    
    @Test
    void testColumnWithProps() {
        ColumnProps props = new ColumnProps()
            .spacingOf(10)
            .paddingAll(20)
            .centerHorizontally();
        
        Column column = new Column(props);
        
        assertNotNull(column);
    }
    
    @Test
    void testColumnWithPropsAndStyler() {
        ColumnProps props = new ColumnProps().spacingOf(5);
      //  ColumnStyler styler = new ColumnStyler().bgColor("#ffffff");
        
        Column column = new Column(props);
        
        assertNotNull(column);
        assertNotNull(props);
    }

    @Test
    @SuppressWarnings("unchecked")
    void whenEmptyShowsPlaceholderOnlyWhileTheListIsEmpty() {
        ForEachState<String, Text> items = mock(ForEachState.class);
        ReadableState<List<String>> state = mock(ReadableState.class);
        when(items.getState()).thenReturn(state);
        when(items.getComponents()).thenReturn(List.of());

        Column column = new Column().items(items, 8).whenEmpty(() -> new Text("vazio"));
        ArgumentCaptor<Consumer<List<String>>> listener = ArgumentCaptor.forClass(Consumer.class);
        verify(state).subscribe(listener.capture());
        VBox box = (VBox) ((VBox) column.getJavaFxNode()).getChildren().getFirst();

        assertEquals(1, box.getChildren().size(), "an empty list shows the placeholder");
        Node firstPlaceholder = box.getChildren().getFirst();

        Text doc = new Text("NF-e 1");
        when(items.getComponents()).thenReturn(List.of(doc));
        listener.getValue().accept(List.of("NF-e 1"));
        assertEquals(List.of(doc.getJavaFxNode()), box.getChildren(), "the first item replaces the placeholder");

        when(items.getComponents()).thenReturn(List.of());
        listener.getValue().accept(List.of());
        assertEquals(1, box.getChildren().size(), "emptying the list brings the placeholder back");
        assertNotSame(firstPlaceholder, box.getChildren().getFirst(), "the placeholder is rebuilt each time");
    }

    @Test
    void whenEmptyWithoutReactiveItemsFails() {
        Column column = new Column().children(new Text("fixo"));
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> column.whenEmpty(() -> new Text("vazio")));
        assertTrue(error.getMessage().contains("items"));
    }
}
