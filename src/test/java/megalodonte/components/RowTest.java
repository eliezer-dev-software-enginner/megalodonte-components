package megalodonte.components;

import javafx.scene.layout.HBox;
import megalodonte.base.state.ForEachState;
import megalodonte.base.state.ReadableState;
import megalodonte.components.layout_components.Row;
import megalodonte.props.RowProps;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RowTest {
    
    @Test
    void testEmptyRowCreation() {
        Row row = new Row();
        
        assertNotNull(row);
    }
    
    @Test
    void testRowWithProps() {
        RowProps props = new RowProps()
            .spacingOf(15)
            .bottomVertically();
        
        Row row = new Row(props);
        
        assertNotNull(row);
        assertNotNull(props);
    }
    
    @Test
    void testRowWithPropsAndStyler() {
        RowProps props = new RowProps().spacingOf(10);
        
        Row row = new Row(props);
        
        assertNotNull(row);
    }

    @Test
    @SuppressWarnings("unchecked")
    void reactiveItemsAcceptSpacing() {
        ForEachState<String, Text> items = mock(ForEachState.class);
        ReadableState<List<String>> state = mock(ReadableState.class);
        when(items.getComponents()).thenReturn(List.of(new Text("A"), new Text("B")));
        when(items.getState()).thenReturn(state);

        Row row = new Row().items(items, 10);

        HBox outer = (HBox) row.getJavaFxNode();
        HBox reactiveItems = (HBox) outer.getChildren().getFirst();
        assertEquals(10, reactiveItems.getSpacing());
        assertEquals(2, reactiveItems.getChildren().size());
    }

    @Test
    @SuppressWarnings("unchecked")
    void whenEmptySwapsPlaceholderAndItems() {
        ForEachState<String, Text> items = mock(ForEachState.class);
        ReadableState<List<String>> state = mock(ReadableState.class);
        Text a = new Text("A");
        when(items.getState()).thenReturn(state);
        when(items.getComponents()).thenReturn(List.of(a));

        Row row = new Row().items(items).whenEmpty(() -> new Text("nada"));
        ArgumentCaptor<Consumer<List<String>>> listener = ArgumentCaptor.forClass(Consumer.class);
        verify(state).subscribe(listener.capture());
        HBox box = (HBox) ((HBox) row.getJavaFxNode()).getChildren().getFirst();
        assertEquals(List.of(a.getJavaFxNode()), box.getChildren(), "a non-empty list shows no placeholder");

        when(items.getComponents()).thenReturn(List.of());
        listener.getValue().accept(List.of());
        assertEquals(1, box.getChildren().size(), "an emptied list shows the placeholder");
        assertNotSame(a.getJavaFxNode(), box.getChildren().getFirst());
    }
}
