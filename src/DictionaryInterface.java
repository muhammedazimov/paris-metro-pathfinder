import java.util.Iterator;

public interface DictionaryInterface<K, V> {
    V add(K key, V value);
    V remove(K key);
    V getValue(K key);
    boolean contains(K key);
    boolean isEmpty();
    int getSize();
    public void clear();
    Iterator<K> getKeyIterator();
    Iterator<V> getValueIterator();
}