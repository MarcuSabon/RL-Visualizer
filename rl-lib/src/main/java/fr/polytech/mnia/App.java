package fr.polytech.mnia;

public class App 
{
    public static void main( String[] args ) throws Exception{           
        
        SimpleRunner sr = new SimpleRunner() ;
        sr.execSequence() ; 
        System.out.println("\n\n\n\n====================[ Fin Simple ]====================\n\n\n\n");
        YouTubeRunner yr = new YouTubeRunner() ;
        yr.execSequence() ; 
        System.out.println("\n\n\n\n====================[ Fin YouTube ]====================\n\n\n\n");
        // SchedulerRunner sc = new SchedulerRunner() ;
        // sc.execSequence();

        TicTacToeRunner tr = new TicTacToeRunner() ;
        tr.execSequence();

        System.out.println("\n\n\n\n====================[ Fin TicTacToe ]====================\n\n\n\n");

        Evironnement env = new Evironnement(new SimpleRunner()) ;


        Evironnement env2 = new Evironnement(new YouTubeRunner()) ;
        System.out.println(env.getState().eval("res"));
        System.out.println(env.getActions().toString());

        System.exit(0);
    }    
}
