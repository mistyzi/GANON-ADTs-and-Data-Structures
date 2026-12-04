package implementations;

import exceptions.EmptyQueueException;
import utilities.Iterator;
import utilities.QueueADT;

/**
 * A doubly linked list-backed implementation of the {@link QueueADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class delegates all storage to an internal {@link MyDLL}, treating
 * index {@code 0} as the front of the queue and the last index as the back.
 * {@link #enqueue(String)} appends to the back; {@link #dequeue()} and
 * {@link #peek()} access the front. A queue follows a
 * <strong>First-In, First-Out (FIFO)</strong> ordering policy: the first
 * element enqueued is the first one returned.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyQueue<E>}), allowing any object type to be stored in the queue.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 */
public class MyQueue implements QueueADT
{
    /** Backing list; index 0 is the front of the queue, the last index is the back. */
    private final MyDLL list;

    /**
     * Constructs an empty {@code MyQueue}.
     */
    public MyQueue()
    {
        this.list = new MyDLL();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void enqueue( String toAdd ) throws NullPointerException
    {
        if ( toAdd == null )
        {
            throw new NullPointerException( "Cannot enqueue a null element onto MyQueue." );
        }
        this.list.add( toAdd );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String dequeue() throws EmptyQueueException
    {
        if ( this.list.isEmpty() )
        {
            throw new EmptyQueueException( "Cannot dequeue from an empty queue." );
        }
        return this.list.remove( 0 );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String peek() throws EmptyQueueException
    {
        if ( this.list.isEmpty() )
        {
            throw new EmptyQueueException( "Cannot peek at an empty queue." );
        }
        return this.list.get( 0 );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void dequeueAll()
    {
        this.list.clear();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty()
    {
        return this.list.isEmpty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains( String toFind ) throws NullPointerException
    {
        if ( toFind == null )
        {
            throw new NullPointerException( "Cannot search MyQueue for a null element." );
        }
        return this.list.contains( toFind );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int search( String toFind )
    {
        if ( toFind == null )
        {
            return -1;
        }
        int index = this.list.indexOf( toFind );
        return ( index == -1 ) ? -1 : index + 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator iterator()
    {
        return this.list.iterator();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals( QueueADT that )
    {
        if ( that == null )
        {
            return false;
        }
        if ( that == this )
        {
            return true;
        }
        if ( this.size() != that.size() )
        {
            return false;
        }

        Iterator thisIt = this.iterator();
        Iterator thatIt = that.iterator();
        while ( thisIt.hasNext() && thatIt.hasNext() )
        {
            if ( !thisIt.next().equals( thatIt.next() ) )
            {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String[] toArray( String[] holder ) throws NullPointerException
    {
        if ( holder == null )
        {
            throw new NullPointerException( "Holder array passed to toArray must not be null." );
        }
        return this.list.toArray( holder );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size()
    {
        return this.list.size();
    }
}
