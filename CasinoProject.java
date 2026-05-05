import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Random;
import java.util.Scanner;

public class CasinoProject {
    private static int balance = 0;
    private static Scanner scanner = new Scanner ( System.in );
    private static final String SAVE_FILE = "balance.txt";

    // The array for the deck (For BlackJack)
    private static Card [ ] deck = new Card [ 52 ];

    public static void main ( String [ ] args ) {

        loadBalance ( );

        // Immediate check: If balance is 0 or negative, force a reset before anything else
        if ( balance <= 0 ) {
            System.out.println ( "\n--- YOUR BALANCE IS DEPLETED OR INVALID ---" );
            resetBalance ( );
        }

        System.out.print ( "Enter your bet (This will be for every round):    ");
        int betAmount = scanner.nextInt ( ); 
 
        setupDeck ( );
        
        boolean active = true;
        while ( active ) {
            // Safety check
            if ( balance <= 0 ) {
                System.out.println ( "\n--- YOUR BALANCE IS DEPLETED ---" );
                resetBalance ( );
            }

            System.out.println ( "\n--- CASINO HUB (Balance: $" + balance + ") ---" );
            System.out.println ( "1. Blackjack" );
            System.out.println ( "2. Roulette" );
            System.out.println ( "3. Deposit Funds" );
            System.out.println ( "4. Quit" );
            System.out.print ( "Selection: " );

            int choice = scanner.nextInt ( );
            scanner.nextLine ( ); 

            if ( choice == 1 ) {
                if ( balance >= betAmount ) {
                    playBlackjack ( betAmount );
                    saveBalance ( );
                } else {
                    System.out.println ( "Insufficient funds! Please deposit more." );
                }
            } else if ( choice == 2 ) {
                if ( balance >= betAmount ) {
                    playRoulette ( betAmount );
                    saveBalance ( );
                } else {
                    System.out.println ( "Insufficient funds! Please deposit more." );
                }
            } else if ( choice == 3 ) {
                depositFunds ( );
            } else if ( choice == 4 ) {
                System.out.println ( "Final Balance: $" + balance );
                active = false;
            } else {
                System.out.println ( "Invalid Option." );
            }
        }
    }

    private static void resetBalance ( ) {
        System.out.print ( "Enter your new starting balance:    " );
        balance = scanner.nextInt ( );
        scanner.nextLine ( ); 
        saveBalance ( );
    }

    private static void depositFunds ( ) {
        System.out.print ( "Enter amount to deposit:    " );
        int amount = scanner.nextInt ( );
        if ( amount > 0 ) {
            balance += amount;
            saveBalance ( );
            System.out.println ( "Successfully added $" + amount + ". New balance: $" + balance );
        } else {
            System.out.println ( "Invalid amount." );
        }
    }

    private static void loadBalance ( ) {
        try {
            File file = new File ( SAVE_FILE );
            if ( file.exists ( ) ) {
                Scanner fileReader = new Scanner ( file );
                if ( fileReader.hasNextInt ( ) ) {
                    balance = fileReader.nextInt ( );
                    System.out.println ( "Welcome back! Loaded balance: $" + balance );
                }
                fileReader.close ( );
            } else {
                // If file doesn't exist, force a starting balance
                System.out.print ( "No save file found. Enter your starting balance:    " );
                balance = scanner.nextInt ( );
                saveBalance ( );
            }
        } catch ( FileNotFoundException e ) {
            System.out.println ( "Error reading save file." );
        }
    }

    private static void saveBalance ( ) {
        try {
            PrintWriter writer = new PrintWriter ( SAVE_FILE );
            writer.println ( balance );
            writer.close ( );
        } catch ( FileNotFoundException e ) {
            System.out.println ( "Error saving your balance." );
        }
    }

    public static void setupDeck ( ) {
        String [ ] suits = { "Hearts", "Diamonds", "Clubs", "Spades" };
        String [ ] names = { "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Jack", "Queen", "King", "Ace" };
        int [ ] values = { 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 };

        int count = 0;
        for ( int s = 0; s < 4; s++ ) {
            for ( int i = 0; i < 13; i++ ) {
                deck [ count ] = new Card ( names [ i ] + " of " + suits [ s ], values [ i ] );
                count++;
            }
        }
    }

    public static void playBlackjack ( int betAmount ) {
        Random rand = new Random ( );
        Card pCard1 = drawCard ( rand );
        Card pCard2 = drawCard ( rand );
        int playerTotal = pCard1.value + pCard2.value;
        int dealerTotal = drawCard ( rand ).value;

        System.out.println ( "\n--- BLACKJACK ---" );
        System.out.println( "Dealer shows: " + dealerTotal );
        System.out.println( "You have: " + pCard1.name + " and " + pCard2.name );
        System.out.println( "Your current total: " + playerTotal );

        while ( playerTotal < 21 ) {
            System.out.print ( "\n(H)it or (S)tand? " );
            String move = scanner.nextLine ( ).toLowerCase ( );
            if ( move.equals ( "h" ) ) {
                Card drawn = drawCard ( rand );
                playerTotal += drawn.value;
                System.out.println ( "You drew a: " + drawn.name );
                System.out.println ( "New total: " + playerTotal );
            } else {
                break;
            }
        }

        if ( playerTotal > 21 ) {
            System.out.println ( "Bust! You lose." );
            balance -= betAmount;
        } else {
            while ( dealerTotal < 17 ) {
                dealerTotal += drawCard ( rand ).value;
            }
            System.out.println ( "\n--- FINAL SCORES ---" ) ;
            System.out.println ( "Your Total: " + playerTotal ) ;
            System.out.println ( "Dealer Total: " + dealerTotal );

            if ( dealerTotal > 21 || playerTotal > dealerTotal ) {
                System.out.println ( "Outcome: You Win!" );
                balance += betAmount;
            } else if ( playerTotal < dealerTotal ) {
                System.out.println ( "Outcome: Dealer Wins." );
                balance -= betAmount;
            } else {
                System.out.println ( "Outcome: Push (Tie)." );
            }
        }
    }

    public static void playRoulette ( int betAmount ) {
        Random rand = new Random ( );
        System.out.println ( "\n--- ROULETTE ---" );
        System.out.print ( "Enter your bet (e.g., 'Red, 8' or '15' or 'Black'):    " );
        String input = scanner.nextLine ( ).toLowerCase ( );
        
        int winningNumber = rand.nextInt ( 37 );
        System.out.println ( "The wheel spins... it landed on " + winningNumber + "!" );

        int totalWinnings = 0;
        int totalCost = 0;

        if ( input.matches ( ".*\\d+.*" ) ) {
            String numberPart = input.replaceAll ( "[^0-9]", "" );
            int guessedNumber = Integer.parseInt ( numberPart );
            totalCost += betAmount;
            
            if ( guessedNumber == winningNumber ) {
                System.out.println ( "You hit the number " + guessedNumber + "! (Win $35x)" );
                totalWinnings += ( betAmount * 35 );
            } else {
                System.out.println ( "The number " + guessedNumber + " did not hit." );
            }
        }

        if ( input.contains ( "red" ) || input.contains ( "black" ) ) {
            totalCost += betAmount;
            boolean isWinningRed = ( winningNumber != 0 && isRed ( winningNumber ) );
            boolean isWinningBlack = ( winningNumber != 0 && !isRed ( winningNumber ) );

            if ( input.contains ( "red" ) && isWinningRed ) {
                System.out.println ( "Red hit! (Win 1x)" );
                totalWinnings += ( betAmount * 2 );
            } else if ( input.contains ( "black" ) && isWinningBlack ) {
                System.out.println ( "Black hit! (Win 1x)" );
                totalWinnings += ( betAmount * 2 );
            } else {
                System.out.println ( "Color bet lost." );
            }
        }

        balance = balance - totalCost + totalWinnings;
        System.out.println ( "Net result: $" + ( totalWinnings - totalCost ) );
    }

    private static boolean isRed ( int n ) {
        int [ ] redNumbers = { 1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36 };
        for ( int r : redNumbers ) {
            if ( n == r ) return true;
        }
        return false;
    }

    public static Card drawCard ( Random r ) {
        return deck [ r.nextInt ( deck.length ) ];
    }
}

class Card {
    String name;
    int value;

    public Card ( String cardName, int cardValue ) {
        this.name = cardName;
        this.value = cardValue;
    }
}