package StackOverflow.entity;

// equals/hashCode make Tag a value: tags live in a Set, so two
// Tag("java") instances must count as the same tag.
public class Tag {
    private final String name;

    public Tag(String name) {
        this.name = name.toLowerCase();
    }

    public String getName() { return name; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Tag)) return false;
        Tag tag = (Tag) other;
        return this.name.equals(tag.name);
    }

    @Override
    public int hashCode() { return name.hashCode(); }

    @Override
    public String toString() { return name; }
}
