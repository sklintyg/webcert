/**
 * The sort control in a list table's header: `@inera/ids-design` 9.6.1's
 * `ids-data-table__sort-button`, from `data-table.css`, which `Table` imports. The unsorted column
 * shows `swap-vertical`, as Figma 50:7257 draws on every header; the sorted one an arrow for its
 * direction, which IDS has no sort-state class for. The icon takes the button's colour and sits in
 * the button's centre: IDS's button is a block, which would set the icon on its top line. The click
 * reaches the header cell, which sorts.
 */
export function SortingArrow({ id, orderBy, ascending }: { id: string; orderBy: string; ascending: boolean }) {
  if (id === orderBy) {
    return (
      <button
        className="ids-data-table__sort-button inline-flex items-center justify-center"
        aria-label={`Byt till att sortera ${ascending ? 'fallande' : 'stigande'}`}
      >
        <span
          className={`${ascending ? 'ids-icon-arrow-up-small' : 'ids-icon-arrow-down-small'} ids-icon--s`}
          aria-hidden="true"
          data-testid="sort-icon"
          aria-label={`Kolumnen sorteras ${ascending ? 'stigande' : 'fallande'}`}
        />
      </button>
    )
  } else {
    return (
      <button className="ids-data-table__sort-button inline-flex items-center justify-center" aria-label="Sortera på kolumn">
        <span className="ids-icon-swap-vertical ids-icon--m" aria-hidden="true" data-testid="sort-icon" />
      </button>
    )
  }
}
