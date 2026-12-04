package parser;

/**
 * Helper methods for recognising and pairing the four bracket types the
 * parser cares about: <code>( ) &#123; &#125; [ ] &lt; &gt;</code>.
 * <p>
 * Every bracket is stored in the stack and queues as a {@link String}
 * "token" of the form {@code "line:column:symbol"} (for example
 * <code>"12:5:&#123;"</code>), because the course ADTs only hold {@link String}s.
 * This class builds and reads those tokens so the encoding lives in one place.
 * </p>
 *
 * <p><strong>Angle brackets:</strong> in source code, {@code <} and
 * {@code >} are usually comparison operators ({@code a < b},
 * {@code x <= y}) rather than brackets. By default this class only treats
 * them as brackets when they are written like one (e.g. {@code <stdio.h>},
 * {@code List<String>}, {@code <tag>}). Strict mode treats every
 * {@code <} and {@code >} as a bracket.</p>
 *
 * <p>This class only has static members and cannot be instantiated.</p>
 */
public final class Bracket
{
    /** All opening brackets, in the same order as {@link #CLOSERS}. */
    private static final String OPENERS = "({[<";

    /** All closing brackets, in the same order as {@link #OPENERS}. */
    private static final String CLOSERS = ")}]>";

    /** Separator between the line number and the symbol in a token. */
    private static final char SEPARATOR = ':';

    /**
     * Prevents instantiation of this utility class.
     */
    private Bracket()
    {
    }

    /**
     * Returns whether the character is one of <code>( &#123; [ &lt;</code>.
     *
     * @param c the character to test
     * @return {@code true} if {@code c} is an opening bracket
     */
    public static boolean isOpening( char c )
    {
        return OPENERS.indexOf( c ) >= 0;
    }

    /**
     * Returns whether the character is one of <code>) &#125; ] &gt;</code>.
     *
     * @param c the character to test
     * @return {@code true} if {@code c} is a closing bracket
     */
    public static boolean isClosing( char c )
    {
        return CLOSERS.indexOf( c ) >= 0;
    }

    /**
     * Returns whether {@code open} and {@code close} form a pair, e.g.
     * {@code '('} and {@code ')'}.
     *
     * @param open  an opening bracket
     * @param close a closing bracket
     * @return {@code true} if the two brackets match each other
     */
    public static boolean matches( char open, char close )
    {
        int i = OPENERS.indexOf( open );
        return i >= 0 && CLOSERS.charAt( i ) == close;
    }

    /**
     * Returns the closing bracket that pairs with the given opening bracket.
     *
     * @param open an opening bracket
     * @return the matching closing bracket
     * @throws IllegalArgumentException if {@code open} is not an opening bracket
     */
    public static char closerFor( char open )
    {
        int i = OPENERS.indexOf( open );
        if( i < 0 )
        {
            throw new IllegalArgumentException( "Not an opening bracket: " + open );
        }
        return CLOSERS.charAt( i );
    }

    /**
     * Returns the opening bracket that pairs with the given closing bracket.
     *
     * @param close a closing bracket
     * @return the matching opening bracket
     * @throws IllegalArgumentException if {@code close} is not a closing bracket
     */
    public static char openerFor( char close )
    {
        int i = CLOSERS.indexOf( close );
        if( i < 0 )
        {
            throw new IllegalArgumentException( "Not a closing bracket: " + close );
        }
        return OPENERS.charAt( i );
    }

    /**
     * Decides whether the character at {@code index} in {@code line} should be
     * treated as a bracket.
     * <p>
     * Parentheses, braces and square brackets always count. For {@code <} and
     * {@code >}, strict mode always counts them; otherwise they are skipped
     * when they look like operators: {@code <}/{@code >} followed by a space,
     * {@code =} or the same symbol ({@code <<}, {@code >>}), {@code >}
     * preceded by a space, and the arrow {@code ->}.
     * </p>
     *
     * @param line   the full line of text
     * @param index  position of the character to check
     * @param strict {@code true} to treat every {@code <} and {@code >} as a bracket
     * @return {@code true} if the character should be parsed as a bracket
     */
    public static boolean isBracketAt( String line, int index, boolean strict )
    {
        char c = line.charAt( index );
        if( c != '<' && c != '>' )
        {
            return isOpening( c ) || isClosing( c );
        }
        if( strict )
        {
            return true;
        }

        char prev = charAt( line, index - 1 );
        char next = charAt( line, index + 1 );

        if( c == '<' )
        {
            // Skip  a < b,  a <= b,  a << 2
            return !Character.isWhitespace( next ) && next != '=' && next != '<' && prev != '<';
        }

        // c == '>': skip  a > b,  a >= b,  ->,  =>,  a >> 2
        if( Character.isWhitespace( prev ) || prev == '-' || prev == '=' || next == '=' )
        {
            return false;
        }
        if( prev == '>' && Character.isWhitespace( charAt( line, index - 2 ) ) )
        {
            return false;
        }
        return true;
    }

    /**
     * Returns the character at {@code index}, or a space when the index is
     * outside the line. Lets the neighbour checks treat line edges as spaces.
     *
     * @param line  the line of text
     * @param index the position to read
     * @return the character at that position, or {@code ' '} if out of range
     */
    private static char charAt( String line, int index )
    {
        return index >= 0 && index < line.length() ? line.charAt( index ) : ' ';
    }

    /**
     * Builds a token string recording a bracket and where it was found.
     *
     * @param symbol     the bracket character
     * @param lineNumber the 1-based line number
     * @param column     the 1-based column within the line
     * @return a token such as <code>"12:5:&#123;"</code>
     */
    public static String toToken( char symbol, int lineNumber, int column )
    {
        return lineNumber + String.valueOf( SEPARATOR ) + column + SEPARATOR + symbol;
    }

    /**
     * Reads the bracket character back out of a token.
     *
     * @param token a token made by {@link #toToken(char, int, int)}
     * @return the bracket character
     */
    public static char symbolOf( String token )
    {
        return token.charAt( token.length() - 1 );
    }

    /**
     * Reads the line number back out of a token.
     *
     * @param token a token made by {@link #toToken(char, int, int)}
     * @return the 1-based line number
     */
    public static int lineOf( String token )
    {
        return Integer.parseInt( token.substring( 0, token.indexOf( SEPARATOR ) ) );
    }

    /**
     * Reads the column back out of a token.
     *
     * @param token a token made by {@link #toToken(char, int, int)}
     * @return the 1-based column
     */
    public static int columnOf( String token )
    {
        int first = token.indexOf( SEPARATOR );
        int second = token.indexOf( SEPARATOR, first + 1 );
        return Integer.parseInt( token.substring( first + 1, second ) );
    }

    /**
     * Returns whether token {@code a} appears earlier in the file than token {@code b}.
     *
     * @param a the first token
     * @param b the second token
     * @return {@code true} if {@code a} comes before {@code b}
     */
    public static boolean comesBefore( String a, String b )
    {
        int lineA = lineOf( a );
        int lineB = lineOf( b );
        return lineA < lineB || ( lineA == lineB && columnOf( a ) < columnOf( b ) );
    }
}
