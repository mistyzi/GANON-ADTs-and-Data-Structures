package parser;

import java.io.BufferedReader;
import java.io.IOException;

import exceptions.EmptyQueueException;
import implementations.MyQueue;
import implementations.MyStack;
import utilities.Iterator;

/**
 * Checks text for unbalanced or badly nested brackets using the course's
 * {@link MyStack} and {@link MyQueue} implementations.
 * <p>
 * The approach is based on Kitty's Parser Algorithm (supplied with the
 * assignment), using a stack of open brackets plus an error queue and an
 * extras queue:
 * </p>
 * <ol>
 *   <li>Each opening bracket is pushed on the stack.</li>
 *   <li>For each closing bracket:
 *     <ul>
 *       <li>if it matches the top of the stack, the top is popped (all is well);</li>
 *       <li>else, if a matching opener is deeper in the stack, every opener above
 *           it is popped into the error queue (they were never closed) and the
 *           match is popped;</li>
 *       <li>otherwise it has no opener at all and goes in the extras queue.</li>
 *     </ul>
 *   </li>
 *   <li>At end of file, anything left on the stack goes in the error queue.</li>
 *   <li>The two queues are then compared. An unclosed opener and a stray closer
 *       of the same kind on the same line, with the opener first, are one
 *       crossed pair such as {@code ( [ ) ]} and are reported as a single
 *       nesting error. Everything else is reported on its own.</li>
 * </ol>
 * <p>
 * Kitty's version silently cancels any queued opener/closer pair. That
 * hides crossed pairs like {@code ([)]}, which the assignment calls
 * incorrect, and can pair brackets that are far apart (for example an extra
 * {@code ]} on line 4 with an extra {@code [} on line 17), so both go
 * unreported. This class reports crossed pairs and only pairs brackets on
 * the same line.
 * </p>
 * <p>
 * Each bracket is stored as a token {@code "line:column:symbol"} (see
 * {@link Bracket}) so every error can be reported with its position. Errors
 * are returned in the order they occur in the file.
 * </p>
 */
public class BracketParser
{
    /** Whether every {@code <} and {@code >} counts as a bracket. */
    private final boolean strictAngles;

    /** Opening brackets still waiting for their closer. */
    private MyStack stack;

    /** Opening brackets that were never closed. */
    private MyQueue errorQ;

    /** Closing brackets that had no matching opener anywhere on the stack. */
    private MyQueue extrasQ;

    /**
     * Creates a parser that skips {@code <} and {@code >} when they look like
     * comparison operators.
     */
    public BracketParser()
    {
        this( false );
    }

    /**
     * Creates a parser.
     *
     * @param strictAngles {@code true} to treat every {@code <} and {@code >}
     *                     as a bracket, {@code false} to skip ones that look
     *                     like operators (e.g. {@code a < b})
     */
    public BracketParser( boolean strictAngles )
    {
        this.strictAngles = strictAngles;
    }

    /**
     * Reads all lines from {@code reader} and returns a description of every
     * bracket error found, sorted by line number.
     *
     * @param reader source of the text to check; read to the end but not closed
     * @return one message per error, e.g. {@code "Line 9: Unexpected ')' ..."},
     *         in file order;
     *         an empty array if the brackets are all correct
     * @throws IOException          if the reader fails
     * @throws NullPointerException if {@code reader} is {@code null}
     */
    public String[] parse( BufferedReader reader ) throws IOException
    {
        if( reader == null )
        {
            throw new NullPointerException( "Reader cannot be null." );
        }

        stack = new MyStack();
        errorQ = new MyQueue();
        extrasQ = new MyQueue();

        String line;
        int lineNumber = 0;
        while( ( line = reader.readLine() ) != null )
        {
            lineNumber++;
            parseLine( line, lineNumber );
        }

        // Anything still open at EOF was never closed.
        while( !stack.isEmpty() )
        {
            errorQ.enqueue( stack.pop() );
        }

        return reconcileQueues();
    }

    /**
     * Processes every bracket on one line.
     *
     * @param line       the text of the line
     * @param lineNumber its 1-based line number
     */
    private void parseLine( String line, int lineNumber )
    {
        for( int i = 0; i < line.length(); i++ )
        {
            if( !Bracket.isBracketAt( line, i, strictAngles ) )
            {
                continue;
            }
            char c = line.charAt( i );
            String token = Bracket.toToken( c, lineNumber, i + 1 );

            if( Bracket.isOpening( c ) )
            {
                stack.push( token );
            }
            else
            {
                handleClosing( token );
            }
        }
    }

    /**
     * Applies the closing-bracket rules of the algorithm to one token.
     *
     * @param token the closing bracket token
     */
    private void handleClosing( String token )
    {
        char close = Bracket.symbolOf( token );

        // 1. Matches the most recent opener: all is well.
        if( !stack.isEmpty() && Bracket.matches( Bracket.symbolOf( stack.peek() ), close ) )
        {
            stack.pop();
            return;
        }

        // 2. A matching opener further down: everything above it was left unclosed.
        if( stackHasOpenerFor( close ) )
        {
            String top = stack.pop();
            while( !Bracket.matches( Bracket.symbolOf( top ), close ) )
            {
                errorQ.enqueue( top );
                top = stack.pop();
            }
            return;
        }

        // 3. No opener for it anywhere (including an empty stack): an extra closer.
        extrasQ.enqueue( token );
    }

    /**
     * Returns whether any opener on the stack pairs with the given closer.
     *
     * @param close the closing bracket
     * @return {@code true} if a matching opener is on the stack
     */
    private boolean stackHasOpenerFor( char close )
    {
        Iterator it = stack.iterator();
        while( it.hasNext() )
        {
            if( Bracket.matches( Bracket.symbolOf( it.next() ), close ) )
            {
                return true;
            }
        }
        return false;
    }

    /**
     * Empties both queues into one list in file order, pairs up crossed
     * brackets on the same line, and builds the error messages.
     *
     * @return the error messages in the order they occur in the file
     */
    private String[] reconcileQueues()
    {
        int total = errorQ.size() + extrasQ.size();
        String[] tokens = new String[ total ];
        int n = 0;
        while( !errorQ.isEmpty() )
        {
            tokens[ n++ ] = dequeue( errorQ );
        }
        while( !extrasQ.isEmpty() )
        {
            tokens[ n++ ] = dequeue( extrasQ );
        }
        sortByPosition( tokens );

        // partner[i] = index of the bracket that tokens[i] is crossed with, or -1.
        int[] partner = new int[ total ];
        for( int i = 0; i < total; i++ )
        {
            partner[ i ] = -1;
        }
        for( int i = 0; i < total; i++ )
        {
            char close = Bracket.symbolOf( tokens[ i ] );
            if( !Bracket.isClosing( close ) )
            {
                continue;
            }
            // Nearest earlier unpaired opener of the same kind on the same line.
            for( int j = i - 1; j >= 0 && Bracket.lineOf( tokens[ j ] ) == Bracket.lineOf( tokens[ i ] ); j-- )
            {
                if( partner[ j ] == -1 && Bracket.matches( Bracket.symbolOf( tokens[ j ] ), close ) )
                {
                    partner[ i ] = j;
                    partner[ j ] = i;
                    break;
                }
            }
        }

        MyQueue messages = new MyQueue();
        for( int i = 0; i < total; i++ )
        {
            if( partner[ i ] == -1 )
            {
                messages.enqueue( describe( tokens[ i ] ) );
            }
            else if( partner[ i ] > i )
            {
                messages.enqueue( describeCrossed( tokens[ i ], tokens[ partner[ i ] ] ) );
            }
        }
        return messages.toArray( new String[ messages.size() ] );
    }

    /**
     * Sorts tokens into file order (by line, then column) with an insertion sort.
     *
     * @param tokens the tokens to sort in place
     */
    private static void sortByPosition( String[] tokens )
    {
        for( int i = 1; i < tokens.length; i++ )
        {
            String current = tokens[ i ];
            int j = i - 1;
            while( j >= 0 && Bracket.comesBefore( current, tokens[ j ] ) )
            {
                tokens[ j + 1 ] = tokens[ j ];
                j--;
            }
            tokens[ j + 1 ] = current;
        }
    }

    /**
     * Builds the message for a single unclosed opener or stray closer.
     *
     * @param token the bracket token
     * @return a message such as {@code "Line 4: Unexpected ']' at column 27 (no matching '[')"}
     */
    private static String describe( String token )
    {
        char c = Bracket.symbolOf( token );
        String where = "Line " + Bracket.lineOf( token ) + ": ";
        String col = " at column " + Bracket.columnOf( token );
        if( Bracket.isOpening( c ) )
        {
            return where + "'" + c + "'" + col + " is never closed (missing '"
                   + Bracket.closerFor( c ) + "')";
        }
        return where + "Unexpected '" + c + "'" + col + " (no matching '"
               + Bracket.openerFor( c ) + "')";
    }

    /**
     * Builds the message for an opener and closer that cross another pair,
     * e.g. the {@code [} and {@code ]} in {@code ( [ ) ]}.
     *
     * @param open  the opening bracket token
     * @param close the closing bracket token
     * @return a message describing the incorrect nesting
     */
    private static String describeCrossed( String open, String close )
    {
        return "Line " + Bracket.lineOf( open ) + ": Incorrect nesting - '"
               + Bracket.symbolOf( open ) + "' at column " + Bracket.columnOf( open )
               + " is closed by '" + Bracket.symbolOf( close ) + "' at column "
               + Bracket.columnOf( close ) + " after an outer bracket was already closed";
    }

    /**
     * Peeks a queue the parser has already checked is not empty.
     *
     * @param q a non-empty queue
     * @return the head element
     */
    private static String peek( MyQueue q )
    {
        try
        {
            return q.peek();
        }
        catch( EmptyQueueException e )
        {
            throw new IllegalStateException( "Parser queue was unexpectedly empty.", e );
        }
    }

    /**
     * Dequeues from a queue the parser has already checked is not empty.
     *
     * @param q a non-empty queue
     * @return the removed head element
     */
    private static String dequeue( MyQueue q )
    {
        try
        {
            return q.dequeue();
        }
        catch( EmptyQueueException e )
        {
            throw new IllegalStateException( "Parser queue was unexpectedly empty.", e );
        }
    }
}
