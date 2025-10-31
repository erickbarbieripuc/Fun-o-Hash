package hash;

public class HashTableDJB2 extends AbstractHashTable {
    public HashTableDJB2(int capacity) { super(capacity); }

    @Override
    protected int hash(String key, int mod) {
        long h = 5381L;
        for (int i = 0; i < key.length(); i++) {
            h = ((h << 5) + h) + (int)key.charAt(i);
            h %= mod;
        }
        return (int)h;
    }

    @Override
    public String name() { return "DJB2 + Encadeamento Separado"; }
}
