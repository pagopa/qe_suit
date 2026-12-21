package it.pagopa.infrastructure.suit.component.mui;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@XPath(".//*[contains(@class, 'MuiTableRow-root')]")
public interface TableRow extends Component {

    String CELL_XPATH = "./*[self::th or self::td]";

    /** All cells under this row, bound to one selector for bulk reads. */
    @XPath(CELL_XPATH)
    TableCell cells();

    /** Individual cell components, for indexed access and explicit find policies. */
    @XPath(CELL_XPATH)
    List<TableCell> cellComponents();

    /** Reads the cell text in DOM order, including empty cells. */
    default List<String> getRow() {
        var allCells = cells();
        var values = allCells.readAll();
        if (!values.isEmpty() || !allCells.exists()) {
            return values;
        }

        // The adapter's bulk read requires every matching cell to be visible.
        // Preserve the previous per-cell behavior if the DOM contains hidden cells
        // (or the bulk read could not complete), without dropping column positions.
        var components = cellComponents();
        int size = components.size();
        List<String> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add(components.get(i).read());
        }
        return Collections.unmodifiableList(result);
    }
}
