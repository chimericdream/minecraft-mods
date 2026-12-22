package com.chimericdream.opus.core.book;

import com.chimericdream.opus.core.model.Block;
import com.chimericdream.opus.core.model.Document;
import com.chimericdream.opus.core.model.Inline;

import java.util.ArrayList;
import java.util.List;

/**
 * Tidies a page's links to pages that a mod condition removed: a list item that starts with one is dropped (so a
 * chapter's list of its pages needs no conditions of its own), and any other such link becomes plain text.
 */
final class RemovedLinks {
    private final Book book;
    private final BookNode from;

    private RemovedLinks(Book book, BookNode from) {
        this.book = book;
        this.from = from;
    }

    static Document tidy(Book book, BookNode from) {
        return new Document(new RemovedLinks(book, from).blocks(from.document().blocks()));
    }

    private List<Block> blocks(List<Block> blocks) {
        List<Block> out = new ArrayList<>();
        for (Block block : blocks) {
            switch (block) {
                case Block.Heading h -> out.add(new Block.Heading(h.level(), h.anchor(), inlines(h.content())));
                case Block.Paragraph p -> out.add(new Block.Paragraph(inlines(p.content())));
                case Block.Quote q -> out.add(new Block.Quote(blocks(q.blocks())));
                case Block.Callout c -> out.add(new Block.Callout(c.kind(), c.title(), blocks(c.blocks())));
                case Block.Table t -> out.add(new Block.Table(
                    t.aligns(),
                    t.header().stream().map(this::inlines).toList(),
                    t.rows().stream().map(row -> row.stream().map(this::inlines).toList()).toList()
                ));
                case Block.ListBlock l -> {
                    List<Block.ListItem> items = l.items().stream()
                        .filter(item -> !startsWithRemovedLink(item))
                        .map(item -> new Block.ListItem(item.checked(), blocks(item.blocks())))
                        .toList();
                    if (!items.isEmpty()) {
                        out.add(new Block.ListBlock(l.ordered(), l.start(), items));
                    }
                }
                default -> out.add(block);
            }
        }

        return out;
    }

    private List<Inline> inlines(List<Inline> inlines) {
        List<Inline> out = new ArrayList<>();
        for (Inline inline : inlines) {
            if (inline instanceof Inline.Link link) {
                if (isRemoved(link)) {
                    out.addAll(inlines(link.children()));
                } else {
                    out.add(new Inline.Link(link.destination(), link.title(), inlines(link.children()), link.line()));
                }
            } else {
                out.add(inline);
            }
        }

        return out;
    }

    private boolean startsWithRemovedLink(Block.ListItem item) {
        if (item.blocks().isEmpty() || !(item.blocks().get(0) instanceof Block.Paragraph paragraph)) {
            return false;
        }

        for (Inline inline : paragraph.content()) {
            if (inline instanceof Inline.Text text && text.text().isBlank()) {
                continue;
            }

            return inline instanceof Inline.Link link && isRemoved(link);
        }

        return false;
    }

    private boolean isRemoved(Inline.Link link) {
        return book.resolve(from, link.destination()) instanceof LinkTarget.Excluded;
    }
}
