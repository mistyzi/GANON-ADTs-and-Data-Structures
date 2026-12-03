package implementations;

import java.util.Arrays;
import java.util.NoSuchElementException;
import utilities.Iterator;
import utilities.ListADT;

/**
 * A dynamic array-based implementation of the {@link ListADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class stores {@link String} elements in an internally managed array
 * that grows automatically when capacity is reached. The growth amount is
 * determined by a configurable growth rate expressed as a decimal percentage
 * of the current array length (e.g., {@code 0.25} means 25% growth).
 * All index parameters are zero-based unless otherwise noted.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyArrayList<E>}), allowing any object type to be stored in the list.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 */
public class MyArrayList implements ListADT
{
    /** Default initial capacity of the backing array. */
    private static final int DEFAULT_CAPACITY = 10;

    /** Default percentage growth rate applied when resizing the backing array. */
    private static final double DEFAULT_GROWTH_RATE = 0.25;

    /** Internal array storing the list elements. */
    private String[] elements;

    /** Current number of elements stored in the list. */
    private int size;

    /** Decimal growth rate used to calculate array expansion size. */
    private final double growthRate;

    /**
     * Constructs an empty {@code MyArrayList} with the default initial capacity
     * ({@value #DEFAULT_CAPACITY}) and default growth rate ({@value #DEFAULT_GROWTH_RATE}).
     */
    public MyArrayList()
    {
        this( DEFAULT_CAPACITY, DEFAULT_GROWTH_RATE );
    }

    /**
     * Constructs an empty {@code MyArrayList} with the specified initial capacity
     * and the default growth rate ({@value #DEFAULT_GROWTH_RATE}).
     *
     * @param initialCapacity the initial length of the internal array; must be greater than {@code 0}
     * @throws IllegalArgumentException if {@code initialCapacity <= 0}
     */
    public MyArrayList( int initialCapacity )
    {
        this( initialCapacity, DEFAULT_GROWTH_RATE );
    }

    /**
     * Constructs an empty {@code MyArrayList} with the default initial capacity
     * ({@value #DEFAULT_CAPACITY}) and the specified decimal growth rate.
     *
     * @param growthRate the decimal percentage by which the array grows when full; must be greater than {@code 0}
     * @throws IllegalArgumentException if {@code growthRate <= 0}
     */
    public MyArrayList( double growthRate )
    {
        this( DEFAULT_CAPACITY, growthRate );
    }

    /**
     * Constructs an empty {@code MyArrayList} with the specified initial capacity
     * and decimal growth rate.
     *
     * @param initialCapacity the initial length of the internal array; must be greater than {@code 0}
     * @param growthRate      the decimal percentage by which the array grows when full; must be greater than {@code 0}
     * @throws IllegalArgumentException if {@code initialCapacity <= 0} or {@code growthRate <= 0}
     */
    public MyArrayList( int initialCapacity, double growthRate )
    {
        if ( initialCapacity <= 0 )
        {
            throw new IllegalArgumentException( "Initial capacity must be greater than 0: " + initialCapacity );
        }
        if ( growthRate <= 0.0 || Double.isNaN( growthRate ) || Double.isInfinite( growthRate ) )
        {
            throw new IllegalArgumentException( "Growth rate must be a positive finite number: " + growthRate );
        }

        this.elements = new String[initialCapacity];
        this.size = 0;
        this.growthRate = growthRate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size()
    {
        return this.size;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear()
    {
        for ( int i = 0; i < this.size; i++ )
        {
            this.elements[i] = null;
        }
        this.size = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean add( int index, String toAdd ) throws NullPointerException, IndexOutOfBoundsException
    {
        if ( toAdd == null )
        {
            throw new NullPointerException( "Cannot insert null element into MyArrayList." );
        }
        checkIndexForAdd( index );
        ensureCapacity();

        int elementsToShift = this.size - index;
        if ( elementsToShift > 0 )
        {
            System.arraycopy( this.elements, index, this.elements, index + 1, elementsToShift );
        }

        this.elements[index] = toAdd;
        this.size++;
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean add( String toAdd ) throws NullPointerException
    {
        if ( toAdd == null )
        {
            throw new NullPointerException( "Cannot append null element to MyArrayList." );
        }
        ensureCapacity();

        this.elements[this.size] = toAdd;
        this.size++;
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addAll( ListADT toAdd ) throws NullPointerException
    {
        if ( toAdd == null )
        {
            throw new NullPointerException( "Cannot append elements from a null ListADT." );
        }

        boolean modified = false;
        Iterator it = toAdd.iterator();
        while ( it.hasNext() )
        {
            add( it.next() );
            modified = true;
        }
        return modified;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String get( int index ) throws IndexOutOfBoundsException
    {
        checkIndex( index );
        return this.elements[index];
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String remove( int index ) throws IndexOutOfBoundsException
    {
        checkIndex( index );

        String removed = this.elements[index];
        int elementsToShift = this.size - index - 1;
        if ( elementsToShift > 0 )
        {
            System.arraycopy( this.elements, index + 1, this.elements, index, elementsToShift );
        }

        this.size--;
        this.elements[this.size] = null;
        return removed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String remove( String toRemove ) throws NullPointerException
    {
        if ( toRemove == null )
        {
            throw new NullPointerException( "Cannot remove a null element from MyArrayList." );
        }

        int index = indexOf( toRemove );
        if ( index == -1 )
        {
            return null;
        }
        return remove( index );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String set( int index, String toChange ) throws NullPointerException, IndexOutOfBoundsException
    {
        if ( toChange == null )
        {
            throw new NullPointerException( "Cannot set a null element in MyArrayList." );
        }
        checkIndex( index );

        String previous = this.elements[index];
        this.elements[index] = toChange;
        return previous;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty()
    {
        return this.size == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains( String toFind ) throws NullPointerException
    {
        if ( toFind == null )
        {
            throw new NullPointerException( "Cannot search for a null element in MyArrayList." );
        }
        return indexOf( toFind ) != -1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int indexOf( String toFind ) throws NullPointerException
    {
        if ( toFind == null )
        {
            throw new NullPointerException( "Cannot search for a null element in MyArrayList." );
        }

        for ( int i = 0; i < this.size; i++ )
        {
            if ( toFind.equals( this.elements[i] ) )
            {
                return i;
            }
        }
        return -1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String[] toArray( String[] toHold ) throws NullPointerException
    {
        if ( toHold == null )
        {
            throw new NullPointerException( "Target array passed to toArray must not be null." );
        }

        if ( toHold.length < this.size )
        {
            return Arrays.copyOf( this.elements, this.size );
        }

        System.arraycopy( this.elements, 0, toHold, 0, this.size );
        return toHold;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator iterator()
    {
        return new ArrayListIterator();
    }

    /**
     * Expands the backing array according to {@link #growthRate} if it has reached full capacity.
     * Guarantees an expansion of at least one slot even when capacity or growth rate is small.
     */
    private void ensureCapacity()
    {
        if ( this.size >= this.elements.length )
        {
            int growthAmount = Math.max( 1, (int) Math.ceil( this.elements.length * this.growthRate ) );
            int newCapacity = this.elements.length + growthAmount;
            this.elements = Arrays.copyOf( this.elements, newCapacity );
        }
    }

    /**
     * Validates that {@code index} lies within the bounds of existing elements {@code [0, size - 1]}.
     *
     * @param index the index to validate
     * @throws IndexOutOfBoundsException if {@code index < 0} or {@code index >= size}
     */
    private void checkIndex( int index )
    {
        if ( index < 0 || index >= this.size )
        {
            throw new IndexOutOfBoundsException( "Index: " + index + ", Size: " + this.size );
        }
    }

    /**
     * Validates that {@code index} lies within the valid insertion bounds {@code [0, size]}.
     *
     * @param index the insertion index to validate
     * @throws IndexOutOfBoundsException if {@code index < 0} or {@code index > size}
     */
    private void checkIndexForAdd( int index )
    {
        if ( index < 0 || index > this.size )
        {
            throw new IndexOutOfBoundsException( "Index: " + index + ", Size: " + this.size );
        }
    }

    /**
     * Forward-only snapshot iterator over the elements of this {@link MyArrayList}.
     * <p>
     * Captures a deep copy of the active list elements at instantiation so subsequent
     * structural changes to the parent list do not affect active iterations.
     * </p>
     */
    private class ArrayListIterator implements Iterator
    {
        /** Immutable snapshot copy of the list elements at iterator creation. */
        private final String[] snapshot;

        /** Current zero-based traversal index within {@link #snapshot}. */
        private int cursor;

        /**
         * Constructs a new iterator backed by a copy of the list's current elements.
         */
        public ArrayListIterator()
        {
            this.snapshot = Arrays.copyOf( MyArrayList.this.elements, MyArrayList.this.size );
            this.cursor = 0;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean hasNext()
        {
            return this.cursor < this.snapshot.length;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public String next() throws NoSuchElementException
        {
            if ( !hasNext() )
            {
                throw new NoSuchElementException( "No more elements remaining in MyArrayList iterator." );
            }
            return this.snapshot[this.cursor++];
        }
    }
}