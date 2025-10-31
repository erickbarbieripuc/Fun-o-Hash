package hash;

public class HashTableJavaHash extends AbstractHashTable {
    public HashTableJavaHash(int capacity) { super(capacity); }

    @Override
    protected int hash(String key, int mod) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = (int)(((long)h * 31 + (int)key.charAt(i)) % mod);
        }
        return h;
    }

    @Override
    public String name() { return "JavaHash(31x) + Encadeamento Separado"; }
}
