package it.pagopa.infrastructure.suit.component.mui;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

import java.util.ArrayList;
import java.util.List;

@XPath(".//*[contains(@class, 'MuiTable-root')]")
public interface Table extends Component {

    @XPath(".//thead[contains(@class,'MuiTableHead-root')]")
    TableHead tHead();

    @XPath(".//tbody[contains(@class,'MuiTableBody-root')]")
    TableBody tBody();

    default int getTotalRows() {
        return tBody().rows().size();
    }

    default List<String> getColumnHeaders() {
        return readRows(tHead().rows()).stream()
                .flatMap(List::stream)
                .toList();
    }

    /**
     * Reads all cell values from the rows on the currently selected tab and page.
     *
     * @return table rows, each represented by its cell values
     */
    default List<List<String>> readCurrentRows() {
        return readRows(tBody().rows());
    }

    private static List<List<String>> readRows(List<TableRow> rows) {
        // PresentationElementList is live: size() performs a DOM lookup.
        // Avoid AbstractList iteration, which repeatedly evaluates size().
        int size = rows.size();
        List<List<String>> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add(rows.get(i).getRow());
        }
        return List.copyOf(result);
    }
}
