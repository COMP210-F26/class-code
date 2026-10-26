package edu.unc.comp210.collections;
public class MyHashMap<K, V> implements MyMap<K, V> {
    private static final int INITIAL_CAPACITY = 16;

    private MyLinkedList<KeyValuePair<K, V>>[] buckets; // each bucket is a list of pairs
    private int size;                                   // number of key-value pairs

    public MyHashMap() {
        this.buckets = init(INITIAL_CAPACITY);
        this.size = 0;
    }


    @Override
    public int size() {
        return this.size;
    }

    @Override
    public boolean containsKey(K key) {
        return findPair(key) != null;
    }

    @Override
    public V get(K key) {
        KeyValuePair<K, V> pair = findPair(key);
        if (pair == null) {
            return null;
        }
        return pair.getValue();
    }

    @Override
    public V put(K key, V value) {
        KeyValuePair<K, V> pair = findPair(key);
        if (pair != null) {
            V old = pair.getValue(); // key already here: replace the value
            pair.setValue(value);
            return old;
        }

        buckets[index(key)].add(new KeyValuePair<>(key, value));
        size++;
        if (size > buckets.length * 3 / 4) { // load factor 0.75
            resize();
        }
        return null;
    }



    @Override
    public V remove(K key) {
        MyLinkedList<KeyValuePair<K, V>> bucket = buckets[index(key)];
        for (int i = 0; i < bucket.size(); i++) {
            if (key.equals(bucket.get(i).getKey())) {
                size--;
                return bucket.remove(i).getValue();
            }
        }
        return null; // nothing was found
    }





    private MyLinkedList<KeyValuePair<K, V>>[] init(int capacity) {
        MyLinkedList<KeyValuePair<K, V>>[] result = (MyLinkedList<KeyValuePair<K, V>>[]) new MyLinkedList[capacity];
        for (int b = 0; b < capacity; b++) {
            result[b] = new MyLinkedList<>();
        }
        return result;
    }



    private KeyValuePair<K, V> findPair(K key) {
        MyLinkedList<KeyValuePair<K, V>> bucket = buckets[index(key)];
        for (int i = 0; i < bucket.size(); i++) {
            if (key.equals(bucket.get(i).getKey())) {
                return bucket.get(i);
            }
        }
        return null;
    }




    private int index(K key) {
        // hashCode() can be negative, so take the absolute value of the remainder
        return Math.abs(key.hashCode() % buckets.length);
    }

    private void resize() {
        MyLinkedList<KeyValuePair<K, V>>[] old = buckets;
        buckets = init(old.length * 2);
        // every key gets a new index, because index() depends on buckets.length
        for (int b = 0; b < old.length; b++) {
            for (int i = 0; i < old[b].size(); i++) {
                KeyValuePair<K, V> pair = old[b].get(i);
                buckets[index(pair.getKey())].add(pair);
            }
        }
    }

}
