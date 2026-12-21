package it.pagopa.infrastructure.suit.component;

import it.pagopa.infrastructure.suit.component.mui.*;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TableReadTest {

    @Test
    void readsAllCellValuesWithOneBulkReadAndPreservesEmptyCells() {
        TableRow row = mock(TableRow.class, CALLS_REAL_METHODS);
        TableCell cells = mock(TableCell.class);
        when(row.cells()).thenReturn(cells);
        when(cells.readAll()).thenReturn(List.of("Anagrafe", "Attivo", "2", "240", ""));

        assertThat(row.getRow()).containsExactly("Anagrafe", "Attivo", "2", "240", "");

        verify(cells).readAll();
        verifyNoMoreInteractions(cells);
        verify(row, never()).cellComponents();
    }

    @Test
    void preservesLegacyColumnPositionsWhenBulkReadCannotReadHiddenCells() {
        TableRow row = mock(TableRow.class, CALLS_REAL_METHODS);
        TableCell allCells = mock(TableCell.class);
        TableCell visible = mock(TableCell.class);
        TableCell hidden = mock(TableCell.class);
        TableCell trailing = mock(TableCell.class);
        when(row.cells()).thenReturn(allCells);
        when(allCells.readAll()).thenReturn(List.of());
        when(allCells.exists()).thenReturn(true);
        when(row.cellComponents()).thenReturn(List.of(visible, hidden, trailing));
        when(visible.read()).thenReturn("Anagrafe");
        when(hidden.read()).thenReturn(null);
        when(trailing.read()).thenReturn("240");

        assertThat(row.getRow()).isEqualTo(Arrays.asList("Anagrafe", null, "240"));
        verify(allCells).readAll();
        verify(hidden).read();
    }

    @Test
    void returnsEmptyRowWithoutReadingIndividualCellsWhenNoCellsExist() {
        TableRow row = mock(TableRow.class, CALLS_REAL_METHODS);
        TableCell cells = mock(TableCell.class);
        when(row.cells()).thenReturn(cells);
        when(cells.readAll()).thenReturn(List.of());
        when(cells.exists()).thenReturn(false);

        assertThat(row.getRow()).isEmpty();
        verify(row, never()).cellComponents();
    }

    @Test
    @SuppressWarnings("unchecked")
    void readsBodyWithOneSizeLookupAndOneBulkReadPerRow() {
        Table table = mock(Table.class, CALLS_REAL_METHODS);
        TableBody body = mock(TableBody.class);
        List<TableRow> rows = mock(List.class);
        TableRow first = mock(TableRow.class);
        TableRow second = mock(TableRow.class);
        when(table.tBody()).thenReturn(body);
        when(body.rows()).thenReturn(rows);
        when(rows.size()).thenReturn(2);
        when(rows.get(0)).thenReturn(first);
        when(rows.get(1)).thenReturn(second);
        when(first.getRow()).thenReturn(List.of("Anagrafe", "Attivo"));
        when(second.getRow()).thenReturn(List.of("Catasto", "Sospeso"));

        assertThat(table.readCurrentRows()).containsExactly(
                List.of("Anagrafe", "Attivo"), List.of("Catasto", "Sospeso"));

        verify(body).rows();
        verify(rows).size();
        verify(rows).get(0);
        verify(rows).get(1);
        verifyNoMoreInteractions(rows);
        verify(first).getRow();
        verify(second).getRow();
        verifyNoMoreInteractions(first, second);
    }

    @Test
    void readsHeadersInOrderAndRetainsEmptyActionColumn() {
        Table table = mock(Table.class, CALLS_REAL_METHODS);
        TableHead head = mock(TableHead.class);
        TableRow first = mock(TableRow.class);
        TableRow second = mock(TableRow.class);
        when(table.tHead()).thenReturn(head);
        when(head.rows()).thenReturn(List.of(first, second));
        when(first.getRow()).thenReturn(List.of("E-service", "Stato"));
        when(second.getRow()).thenReturn(List.of("Versioni", ""));

        assertThat(table.getColumnHeaders()).containsExactly("E-service", "Stato", "Versioni", "");
    }

    @Test
    void returnsEmptyTableWhenThereAreNoRows() {
        Table table = mock(Table.class, CALLS_REAL_METHODS);
        TableBody body = mock(TableBody.class);
        when(table.tBody()).thenReturn(body);
        when(body.rows()).thenReturn(List.of());

        assertThat(table.readCurrentRows()).isEmpty();
    }
}
