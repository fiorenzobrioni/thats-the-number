"""Where a Problem's next tile enters, and how often that cell still holds a tile (PLANNING.md §4.10, §7.25).

§4.10 has the place always shown after each of the four pushes; §7.25 draws it on empty cells. But a
push empties the edge it leaves, so the cell the tile enters is often one a tile still stands on.
Counted on every Problem of the three frozen files, at every moment of its own fewest way.

Run: python tools/measure/slide_entries.py
"""

import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent.parent / "reference"))
from slide import FILES, PUSHES, line_cells, push  # noqa: E402


def entry(after, p):
    """The first free cell of the edge the tiles left."""
    return next(i for i in (line_cells(p, line)[-1] for line in range(4)) if after[i] == 0)


def main():
    for level in (1, 2, 3):
        pushes = hidden = moments = blind = some = chosen = chosen_hidden = 0
        for text in (FILES / f"problems-{level}.txt").read_text().split("\n"):
            if not text or text.startswith("#"):
                continue
            board, queue, _, _, way = (part.strip() for part in text.split("|"))
            board, queue = [int(v) for v in board.split()], [int(v) for v in queue.split()]
            for step, taken in enumerate(way):
                shown = under = 0
                for p in PUSHES:
                    after, _, changed = push(board, p, "sum")
                    if not changed:
                        continue
                    on_a_tile = board[entry(after, p)] != 0
                    under += on_a_tile
                    shown += not on_a_tile
                    if p == taken:
                        chosen += 1
                        chosen_hidden += on_a_tile
                pushes, hidden = pushes + shown + under, hidden + under
                moments, blind, some = moments + 1, blind + (shown == 0), some + (under > 0)
                board, _, _ = push(board, taken, "sum")
                board[entry(board, taken)] = queue[step]
        print(
            f"level {level}: {moments} moments, {pushes} pushes that change the board; the cell holds a tile now for "
            f"{100 * hidden / pushes:.0f}% of them ({100 * chosen_hidden / chosen:.0f}% of the way's own); "
            f"{100 * some / moments:.0f}% of the moments hide one at least, {100 * blind / moments:.0f}% show none"
        )


if __name__ == "__main__":
    main()
