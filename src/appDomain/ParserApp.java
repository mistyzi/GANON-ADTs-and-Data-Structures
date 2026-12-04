package appDomain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import parser.BracketParser;

/**
 * Command-line entry point for the bracket parser.
 * <p>
 * Usage:
 * </p>
 * <pre>
 * java -jar Parser.jar &lt;file&gt; [more files...] [-strict] [-help]
 * </pre>
 * <ul>
 *   <li>One or more text files may be given; each is parsed and reported separately.</li>
 *   <li>{@code -strict} (or {@code -s}) treats every {@code <} and {@code >} as a
 *       bracket, including comparison operators such as {@code a < b}.</li>
 *   <li>{@code -help} (or {@code -h}, {@code -?}) prints usage.</li>
 *   <li>Options may appear anywhere, in any order, and are not case-sensitive
 *       (they may start with {@code -} or {@code /}).</li>
 * </ul>
 * <p>
 * For each file the program prints every line with a bracket error, in line
 * order, followed by the total number of errors. Problems such as a missing
 * or unreadable file are reported with a clear message instead of a stack trace.
 * </p>
 */
public class ParserApp
{
    /** Usage text shown for {@code -help} or bad arguments. */
    private static final String USAGE =
          "Usage: java -jar Parser.jar <file> [more files...] [-strict] [-help]\n"
        + "  <file>    text file to check for matching ( ) { } [ ] < > brackets\n"
        + "  -strict   treat every < and > as a bracket (by default, comparison\n"
        + "            operators such as  a < b  and  a >= b  are ignored)\n"
        + "  -help     show this message\n"
        + "Options can go in any order and are not case-sensitive.";

    /**
     * Prevents instantiation; this class only provides {@link #main(String[])}.
     */
    private ParserApp()
    {
    }

    /**
     * Reads the command-line arguments, parses each named file and prints the results.
     * Exits with status {@code 0} if every file was read, {@code 1} if there was
     * a usage or file problem.
     *
     * @param args file names and options, in any order
     */
    public static void main( String[] args )
    {
        if( args == null || args.length == 0 )
        {
            System.out.println( "Error: no input file given." );
            System.out.println( USAGE );
            System.exit( 1 );
        }

        boolean strict = false;
        int fileCount = 0;

        // First pass: options (so they can come before or after the file names).
        for( String arg : args )
        {
            if( !isOption( arg ) )
            {
                fileCount++;
                continue;
            }
            String option = arg.substring( 1 ).toLowerCase();
            switch( option )
            {
                case "strict":
                case "s":
                    strict = true;
                    break;
                case "help":
                case "h":
                case "?":
                    System.out.println( USAGE );
                    return;
                default:
                    System.out.println( "Error: unknown option \"" + arg + "\"." );
                    System.out.println( USAGE );
                    System.exit( 1 );
            }
        }

        if( fileCount == 0 )
        {
            System.out.println( "Error: no input file given." );
            System.out.println( USAGE );
            System.exit( 1 );
        }

        // Second pass: parse each file in the order given.
        boolean allRead = true;
        boolean first = true;
        for( String arg : args )
        {
            if( isOption( arg ) )
            {
                continue;
            }
            if( !first )
            {
                System.out.println();
            }
            first = false;
            allRead &= parseFile( arg, strict );
        }

        if( !allRead )
        {
            System.exit( 1 );
        }
    }

    /**
     * Returns whether an argument is an option rather than a file name.
     * A lone {@code "-"} or {@code "/"} is not an option, and nor is a
     * path such as {@code /home/user/file.txt} that exists on disk.
     *
     * @param arg the command-line argument
     * @return {@code true} if it starts with {@code -} or {@code /} and is not a file
     */
    private static boolean isOption( String arg )
    {
        if( arg.length() < 2 )
        {
            return false;
        }
        char first = arg.charAt( 0 );
        if( first == '-' )
        {
            return true;
        }
        return first == '/' && !new File( arg ).exists();
    }

    /**
     * Parses one file and prints its results.
     *
     * @param fileName path of the file to check
     * @param strict   {@code true} to treat every {@code <} and {@code >} as a bracket
     * @return {@code true} if the file was read, {@code false} if it could not be
     */
    private static boolean parseFile( String fileName, boolean strict )
    {
        File file = new File( fileName );
        System.out.println( "Parsing File: " + fileName );

        if( !file.exists() )
        {
            System.out.println( "Error: file \"" + fileName + "\" was not found." );
            return false;
        }
        if( file.isDirectory() )
        {
            System.out.println( "Error: \"" + fileName + "\" is a folder, not a file." );
            return false;
        }
        if( !file.canRead() )
        {
            System.out.println( "Error: file \"" + fileName + "\" cannot be read (check permissions)." );
            return false;
        }

        String[] errors;
        try( BufferedReader reader = new BufferedReader( new FileReader( file ) ) )
        {
            errors = new BracketParser( strict ).parse( reader );
        }
        catch( IOException e )
        {
            System.out.println( "Error: could not read \"" + fileName + "\": " + e.getMessage() );
            return false;
        }

        System.out.println();
        if( errors.length == 0 )
        {
            System.out.println( "File: " + file.getName() + " has no errors." );
        }
        else
        {
            for( String error : errors )
            {
                System.out.println( error );
            }
        }
        System.out.println();
        System.out.println( "Parsing Complete" );
        System.out.println( errors.length + ( errors.length == 1 ? " syntax error" : " syntax errors" )
                            + " found." );
        return true;
    }
}
