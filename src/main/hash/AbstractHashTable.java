package hash;

public abstract class AbstractHashTable {
    private static final double LOAD_FACTOR = 0.75;
    private static final int MAX_INIT_CAP = 32;

    private static final class Node {
        final String key;
        Node next;
        Node(String key, Node next) { this.key = key; this.next = next; }
    }

    private Node[] buckets;
    private int size;
    private long collisions;
    private long insertTimeNanos;
    private long searchTimeNanos;

    protected AbstractHashTable(int initialCapacity) {
        if (initialCapacity <= 0 || initialCapacity > MAX_INIT_CAP)
            throw new IllegalArgumentException("Capacidade inicial deve ser 1..32.");
        buckets = new Node[initialCapacity];
    }

    protected abstract int hash(String key, int mod);

    public void insert(String key) {
        if (key == null) return;
        if (((double)(size + 1) / (double)buckets.length) > LOAD_FACTOR) rehash(buckets.length * 2);
        long t0 = System.nanoTime();
        int idx = indexFor(key, buckets.length);
        if (buckets[idx] != null) collisions++;
        buckets[idx] = new Node(key, buckets[idx]);
        size++;
        insertTimeNanos += (System.nanoTime() - t0);
    }

    public boolean contains(String key) {
        if (key == null) return false;
        long t0 = System.nanoTime();
        int idx = indexFor(key, buckets.length);
        Node n = buckets[idx];
        while (n != null) {
            if (n.key.equals(key)) {
                searchTimeNanos += (System.nanoTime() - t0);
                return true;
            }
            n = n.next;
        }
        searchTimeNanos += (System.nanoTime() - t0);
        return false;
    }

    public int[] bucketSizes() {
        int[] sizes = new int[buckets.length];
        for (int i = 0; i < buckets.length; i++) {
            int c = 0; Node n = buckets[i];
            while (n != null) { c++; n = n.next; }
            sizes[i] = c;
        }
        return sizes;
    }

    public long collisions() { return collisions; }
    public double insertTimeMillis() { return insertTimeNanos / 1_000_000.0; }
    public double searchTimeMillis() { return searchTimeNanos / 1_000_000.0; }
    public abstract String name();

    private int indexFor(String key, int mod) {
        int h = hash(key, mod);
        if (h < 0) h = -h;
        return h % mod;
    }

    private void rehash(int newCap) {
        Node[] old = buckets;
        buckets = new Node[newCap];
        size = 0;
        for (int i = 0; i < old.length; i++) {
            Node n = old[i];
            while (n != null) {
                int idx = indexFor(n.key, buckets.length);
                buckets[idx] = new Node(n.key, buckets[idx]);
                size++;
                n = n.next;
            }
        }
    }
}
