package implementations;

import java.util.EmptyStackException;
import utilities.Iterator;
import utilities.StackADT;

/**
 * An array-backed implementation of the {@link StackADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class delegates all storage to an internal {@link MyArrayList},
 * treating the end of the list as the top of the stack. {@link #push(String)}
 * appends to the end; {@link #pop()} and {@link #peek()} access the last
 * element. A stack follows a <strong>Last-In, First-Out (LIFO)</strong>
 * ordering policy: the last element pushed is the first one returned.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyStack<E>}), allowing any object type to be stored in the stack.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 */
public class MyStack implements StackADT
{
	
	   /** Backing list; the last element in the list is the top of the stack. */
    private final MyArrayList list;

    /**
     * Constructs an empty {@code MyStack}.
     */
    public MyStack()
    {
        this.list = new MyArrayList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void push( String toAdd ) throws NullPointerException
    {
        if ( toAdd == null )
        {
            throw new NullPointerException( "Cannot push a null element onto MyStack." );
        }
        this.list.add( toAdd );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String pop() throws EmptyStackException
    {
        if ( this.list.isEmpty() )
        {
            throw new EmptyStackException();
        }
        return this.list.remove( this.list.size() - 1 );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String peek() throws EmptyStackException
    {
        if ( this.list.isEmpty() )
        {
            throw new EmptyStackException();
        }
        return this.list.get( this.list.size() - 1 );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear()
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
    public boolean contains( String toFind ) throws NullPointerException
    {
        if ( toFind == null )
        {
            throw new NullPointerException( "Cannot search MyStack for a null element." );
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

        for ( int i = this.list.size() - 1; i >= 0; i-- )
        {
            if ( toFind.equals( this.list.get( i ) ) )
            {
                return this.list.size() - i;
            }
        }
        return -1;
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
    public boolean equals( StackADT that )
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
    public int size()
    {
        return this.list.size();
    }
  
}