package implementations;

import java.util.Arrays;
import java.util.NoSuchElementException;
import utilities.Iterator;
import utilities.ListADT;

/**
 * A doubly linked list (DLL) implementation of the {@link ListADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class stores {@link String} elements in a chain of {@link MyDLLNode}
 * objects, each of which holds a reference to both its predecessor ({@code pred})
 * and its successor ({@code succ}). The list maintains explicit {@code head}
 * and {@code tail} references for O(1) access to both ends of the chain.
 * Insertions and removals at arbitrary positions require O(n) traversal.
 * All index parameters are zero-based unless otherwise noted.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyDLL<E>}), allowing any object type to be stored in the list.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 */
public class MyDLL implements ListADT
{
    /** First node of the list, or {@code null} when empty. */
    private MyDLLNode head;

    /** Last node of the list, or {@code null} when empty. */
    private MyDLLNode tail;

    /** Current number of elements stored in the list. */
    private int size;

    /**
     * Constructs an empty {@code MyDLL}.
     */
    public MyDLL()
    {
        this.head = null;
        this.tail = null;
        this.size = 0;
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
        // Unlink every node so nothing retains stale references.
        MyDLLNode current = this.head;
        while ( current != null )
        {
            MyDLLNode next = current.getSucc();
            current.setPred( null );
            current.setSucc( null );
            current.setElement( null );
            current = next;
        }
        this.head = null;
        this.tail = null;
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
            throw new NullPointerException( "Cannot insert null element into MyDLL." );
        }
        checkIndexForAdd( index );

        if ( index == this.size )
        {
            appendNode( toAdd );
            return true;
        }

        MyDLLNode successor = nodeAt( index );
        MyDLLNode predecessor = successor.getPred();
        MyDLLNode node = new MyDLLNode( toAdd, predecessor, successor );

        successor.setPred( node );
        if ( predecessor == null )
        {
            this.head = node;
        }
        else
        {
            predecessor.setSucc( node );
        }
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
            throw new NullPointerException( "Cannot append null element to MyDLL." );
        }
        appendNode( toAdd );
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
        return nodeAt( index ).getElement();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String remove( int index ) throws IndexOutOfBoundsException
    {
        checkIndex( index );
        return unlink( nodeAt( index ) );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String remove( String toRemove ) throws NullPointerException
    {
        if ( toRemove == null )
        {
            throw new NullPointerException( "Cannot remove a null element from MyDLL." );
        }

        MyDLLNode current = this.head;
        while ( current != null )
        {
            if ( toRemove.equals( current.getElement() ) )
            {
                return unlink( current );
            }
            current = current.getSucc();
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String set( int index, String toChange ) throws NullPointerException, IndexOutOfBoundsException
    {
        if ( toChange == null )
        {
            throw new NullPointerException( "Cannot set a null element in MyDLL." );
        }
        checkIndex( index );

        MyDLLNode node = nodeAt( index );
        String previous = node.getElement();
        node.setElement( toChange );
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
            throw new NullPointerException( "Cannot search for a null element in MyDLL." );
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
            throw new NullPointerException( "Cannot search for a null element in MyDLL." );
        }

        int index = 0;
        MyDLLNode current = this.head;
        while ( current != null )
        {
            if ( toFind.equals( current.getElement() ) )
            {
                return index;
            }
            current = current.getSucc();
            index++;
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

        String[] target = ( toHold.length >= this.size )
                ? toHold
                : Arrays.copyOf( toHold, this.size );

        int i = 0;
        MyDLLNode current = this.head;
        while ( current != null )
        {
            target[i++] = current.getElement();
            current = current.getSucc();
        }
        return target;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator iterator()
    {
        return new DLLIterator();
    }

    /**
     * Appends a new node holding {@code element} to the tail of the list in O(1).
     *
     * @param element the non-null element to append
     */
    private void appendNode( String element )
    {
        MyDLLNode node = new MyDLLNode( element, this.tail, null );
        if ( this.tail == null )
        {
            this.head = node;
        }
        else
        {
            this.tail.setSucc( node );
        }
        this.tail = node;
        this.size++;
    }

    /**
     * Unlinks the given node from the chain, repairing head/tail as needed.
     *
     * @param node the node to remove; must belong to this list
     * @return the element that was stored in the removed node
     */
    private String unlink( MyDLLNode node )
    {
        MyDLLNode predecessor = node.getPred();
        MyDLLNode successor = node.getSucc();

        if ( predecessor == null )
        {
            this.head = successor;
        }
        else
        {
            predecessor.setSucc( successor );
        }

        if ( successor == null )
        {
            this.tail = predecessor;
        }
        else
        {
            successor.setPred( predecessor );
        }

        String removed = node.getElement();
        node.setPred( null );
        node.setSucc( null );
        node.setElement( null );
        this.size--;
        return removed;
    }

    /**
     * Returns the node at {@code index}, walking from whichever end is closer.
     * The index must already have been validated.
     *
     * @param index a valid index in {@code [0, size - 1]}
     * @return the node at that position
     */
    private MyDLLNode nodeAt( int index )
    {
        MyDLLNode current;
        if ( index < this.size / 2 )
        {
            current = this.head;
            for ( int i = 0; i < index; i++ )
            {
                current = current.getSucc();
            }
        }
        else
        {
            current = this.tail;
            for ( int i = this.size - 1; i > index; i-- )
            {
                current = current.getPred();
            }
        }
        return current;
    }

    /**
     * Validates that {@code index} lies within {@code [0, size - 1]}.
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
     * Validates that {@code index} lies within the insertion bounds {@code [0, size]}.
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
     * Forward-only snapshot iterator over the elements of this {@link MyDLL}.
     * <p>
     * Copies the list's elements into a private array at instantiation so
     * later structural changes to the parent list do not affect iteration.
     * </p>
     */
    private class DLLIterator implements Iterator
    {
        /** Private snapshot of the list elements at iterator creation. */
        private final String[] snapshot;

        /** Current zero-based traversal index within {@link #snapshot}. */
        private int cursor;

        /**
         * Constructs a new iterator backed by a copy of the list's current elements.
         */
        public DLLIterator()
        {
            this.snapshot = new String[MyDLL.this.size];
            int i = 0;
            MyDLLNode current = MyDLL.this.head;
            while ( current != null )
            {
                this.snapshot[i++] = current.getElement();
                current = current.getSucc();
            }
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
                throw new NoSuchElementException( "No more elements remaining in MyDLL iterator." );
            }
            return this.snapshot[this.cursor++];
        }
    }
}
