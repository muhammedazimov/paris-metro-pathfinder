import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;


public class ArrayDictionary<K,V> implements DictionaryInterface<K,V>{

	
	private Entry<K,V>[] dictionary;//Arrayof unsorted entries
	private int numberOfEntries;
	private boolean initialized = false;
	private final static int DEFAULT_CAPACITY = 25;
	private final static int MAX_CAPACITY = 1000000;
	
	public ArrayDictionary() {
		this(DEFAULT_CAPACITY);
	}
	public ArrayDictionary(int initialCapacity) {
		checkCapacity(initialCapacity);
		Entry<K,V>[] tempDictionary = (Entry<K,V>[]) new Entry[initialCapacity];
		dictionary= tempDictionary;
		numberOfEntries = 0;
		initialized = true;
	}
	private void checkCapacity(int initialCapacity) {
        if (initialCapacity > MAX_CAPACITY)
            throw new ArrayIndexOutOfBoundsException();
    }
	private void checkInitialization() {
        if (!initialized) {
            throw new SecurityException("Dictionary is not Initialize!");
        }

    }
	private void ensureCapacity() {
		int capacity = dictionary.length - 1;
		if (numberOfEntries >= capacity) {
			int newCapacity = 2 * capacity;
			checkCapacity(newCapacity);
			dictionary = Arrays.copyOf(dictionary, newCapacity +1);
		}
		
	}
	
	public V add(K key, V value) {
		checkInitialization();
		if((key==null)|| (value ==null))
			throw new IllegalArgumentException();
		else{
			V result = null;
			int keyIndex = locateIndex(key);
			if(keyIndex < numberOfEntries) {
				result = dictionary[keyIndex].getValue();
				dictionary[keyIndex].setValue(value);
			}
			else {
				dictionary[numberOfEntries] = new Entry<>(key,value);
				numberOfEntries++;
				ensureCapacity();
			}
			return result;
		}
		
		
	}
	private int locateIndex(K key) {
		int index = 0;
		while((index<numberOfEntries)&& !key.equals(dictionary[index].getKey()))
			index++;
		return index;
	}


	public V remove(K key) {
		checkInitialization();
		V result = null;
		int keyIndex = locateIndex(key);
		if(keyIndex < numberOfEntries) {
			result = dictionary[keyIndex].getValue();
			dictionary[keyIndex] = dictionary[numberOfEntries - 1];
			dictionary[numberOfEntries -1]=null;
			numberOfEntries--;
		}
		return result;
	}


	public V getValue(K key) {
        for (int i = 0; i < numberOfEntries; i++) {
            if (key.equals(dictionary[i].getKey())) {
                return dictionary[i].getValue();
            }
        }
        return null;
    }
	public boolean contains(K anEntry) {
        checkInitialization();
        for (int i = 0; i < numberOfEntries; i++) {
            if (anEntry.equals(dictionary[i].getKey())) {
                return true;
            }
        }
        return false;
    }




	


	public boolean isEmpty() {
	
		return numberOfEntries==0;
	}

	@Override
	public int getSize() {
	
		return numberOfEntries;
	}

	
	private class Entry<S,T>{
		private S key;
		private T value;
		
		
		private Entry(S searchKey, T dataValue) {
			key=searchKey;
			value = dataValue;
		}
		private S getKey() {
			return key;
		}
		private T getValue() {
			return value;
		}
		private void setValue(T dataValue) {
			value=dataValue;
		}
		
		
	}


	private class ValueIterator implements Iterator<V> {
	    private int currentIndex;

	    ValueIterator() {
	        currentIndex = 0;
	    }

	    @Override
	    public boolean hasNext() {
	        return currentIndex < numberOfEntries;
	    }

	    @Override
	    public V next() {
	        V result = null;
	        if (hasNext()) {
	            Entry<K, V> currentEntry = dictionary[currentIndex];
	            result = currentEntry.getValue();
	            currentIndex++;
	        } else {
	            throw new NoSuchElementException();
	        }

	        return result;
	    }

	    @Override
	    public void remove() {
	        throw new UnsupportedOperationException();
	    }
	}
	private class KeyIterator implements Iterator<K>{
		private int currentIndex;
		private KeyIterator() {
			currentIndex = 0;
		}
		public boolean hasNext() {
			return currentIndex < numberOfEntries;
		}
		public K next() {
			K result = null;
			if(hasNext()) {
				Entry<K,V> currentEntry = dictionary[currentIndex];
				result= currentEntry.getKey();
				currentIndex++;
			}
			else throw new NoSuchElementException();
			
			return result;
		}
		public void remove() {
			throw new  UnsupportedOperationException();
		}
	}

    public Iterator<K> getKeyIterator() {
        checkInitialization();
        return new KeyIterator();
    }

    public Iterator<V> getValueIterator() {
        checkInitialization();
        return new ValueIterator();
    }
	@Override
	public void clear() {
		for(int i=0; i<numberOfEntries;i++) {
			dictionary[i]=null;
		}
		numberOfEntries=0;
		
	}

	

}

