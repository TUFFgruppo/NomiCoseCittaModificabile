import Thread_Functions.Client_handler;
import  java.io.*;
import java.net.*;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/*
 * Server del gioco Nomi Cose Citta.
 *
 * Il server non ha grafica: apre una porta, aspetta i client e manda messaggi.
 * Il lavoro principale sta in due fasi:
 *
 * FASE 1, la lobby. Il server accetta i client, chiede al primo quanti giocatori
 * giocano oggi, manda a tutti il numero di connessi e chiude la lobby quando il
 * numero è raggiunto.
 *
 * FASE 2, la partita. Il server sceglie una lettera, manda le 6 domande, aspetta
 * le risposte di tutti, manda a tutti le risposte, raccoglie i giudizi, conta i
 * punti e manda la classifica.
 *
 * Questo file è nato dal Server.java del repository. Le due correzioni di oggi
 * sono segnate con la parola CORREZIONE, cosi le trovi subito.
 */
public class Server {

    /*
     * Manda lo stesso messaggio a tutti i client della lista.
     * Ogni Client_handler ha il suo Send, che mette il prefisso di 4 cifre.
     */
    static public void Send_To_All_Clients(Client_handler[] Client_Handler_Class_List, String Msg){
        for(int i = 0; i < Client_Handler_Class_List.length; i++){
            Client_Handler_Class_List[i].Send(Msg);
        }
    }

    /*
     * Controlla se un testo è una stringa di risposte valida, cioè se contiene
     * esattamente una risposta per ogni domanda, divise dalla tilde.
     * Serve perché il server legge l'ultimo messaggio ricevuto: se un client manda
     * un messaggio vuoto, o un messaggio di servizio, non lo prendiamo per risposte.
     */
    static boolean Is_Answer_String(String Testo, int Numero_Domande){
        if(Testo == null || Testo.equals("")){
            return false;
        }
        String[] Pezzi = Testo.split("~");
        return Pezzi.length == Numero_Domande;
    }

    public static void main(String[] args){
        try(var ServerSock = new java.net.ServerSocket()){
            // Questo Scanner non serve piu, resta per non cambiare il file originale.
            Scanner Input = new Scanner(System.in);
            // Generatore per la lettera scelta a caso.
            Random Random_Generator = new Random();


            final int SERVERPORT = 7777;
            final String SERVERIP = InetAddress.getLocalHost().getHostAddress();
            final InetSocketAddress SERVERADDRESS = new InetSocketAddress(SERVERIP, SERVERPORT);
            System.out.println("[Server starting on Address " + SERVERIP + ":" + SERVERPORT + "]");
            ServerSock.bind(SERVERADDRESS);

            // La lista delle classi che gestiscono i client. Ogni Client_handler
            // ha dentro il suo socket e l'ultimo messaggio ricevuto da quel client.
            Client_handler[] Client_Handler_Class_List = new Client_handler[1];
            Client_handler[] Client_Handler_Class_List_Copy = new Client_handler[0];
            // La lista dei thread, uno per ogni client.
            Thread[] Client_Thread_List = new Thread[1];
            Thread[] Client_Thread_List_Copy;

            String Received_String = "";

            // FASE 1: accept loop e lobby.
            // Il primo client che entra decide quanti giocatori devono giocare.

            Socket ClientSock = ServerSock.accept();
            System.out.println("[Connected to client: " + ClientSock.getInetAddress().getHostAddress() + "]");
            Client_handler Handler_Class = new Client_handler(ClientSock);
            Thread Handler_Thread = new Thread(Handler_Class);

            Client_Handler_Class_List[0] = Handler_Class;
            Client_Thread_List[0] = Handler_Thread;
            Client_Thread_List[0].start();

            // Al primo client chiediamo quanti giocatori sono.
            Client_Handler_Class_List[0].Send(Client_Handler_Class_List[0].First_Client_Joined_Msg);

            // Aspettiamo la sua risposta. Il primo client manda un numero.
            Received_String = Client_Handler_Class_List[0].Get_Input();

            while(Received_String.equals("")){Received_String = Client_Handler_Class_List[0].Get_Input();}

            int Max_Lobby_Players = Integer.parseInt(Received_String);

            System.out.println("Max players: " + Max_Lobby_Players);

            // Manda a tutti il numero di giocatori connessi, che adesso è 1.
            Send_To_All_Clients(Client_Handler_Class_List, Integer.toString(Client_Handler_Class_List.length));

            // Resta in attesa finché il numero di giocatori non arriva al massimo.
            while(Max_Lobby_Players > Client_Handler_Class_List.length) {
                ClientSock = ServerSock.accept();
                System.out.println("[Connected to client: " + ClientSock.getInetAddress().getHostAddress() + "]");
                Handler_Class = new Client_handler(ClientSock);
                Handler_Thread = new Thread(Handler_Class);

                // Allunga le due liste di una posizione per il nuovo client.
                Client_Thread_List_Copy = Client_Thread_List.clone();
                Client_Handler_Class_List_Copy = Client_Handler_Class_List.clone();
                Client_Thread_List = new Thread[Client_Thread_List.length+1];
                Client_Handler_Class_List = new Client_handler[Client_Handler_Class_List.length+1];
                // Le due liste devono avere sempre lo stesso numero di posizioni.
                for(int i = 0; i < Client_Thread_List_Copy.length; i++){
                    Client_Thread_List[i] = Client_Thread_List_Copy[i];
                    Client_Handler_Class_List[i] = Client_Handler_Class_List_Copy[i];
                }

                // Mette il nuovo client nell'ultima posizione e fa partire il suo thread.
                Client_Thread_List[Client_Thread_List.length-1] = Handler_Thread;
                Client_Handler_Class_List[Client_Handler_Class_List.length-1] = Handler_Class;
                Client_Thread_List[Client_Thread_List.length-1].start();

                // Manda a tutti il nuovo numero di giocatori connessi.
                Send_To_All_Clients(Client_Handler_Class_List, Integer.toString(Client_Handler_Class_List.length));

            }

            // Il numero è raggiunto: la lobby si chiude e la partita comincia.
            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].Exit_Lobby_Msg);


            // FASE 2: il corpo principale della partita.
            // Ci sono sempre 6 domande.
            System.out.println("[Getting into Phase 2]");

            String Chosen_Letter = Character.toString((char)(Random_Generator.nextInt('z' - 'a') + 'a'));
            String[] Client_Questions = new String[6];
            // Client_Answers[i][j] è la risposta del client i alla domanda j.
            String[][] Client_Answers = new String[Client_Handler_Class_List.length][6];
            /*
             * Risposta_Ricevuta[i] dice se il client i ha già mandato le sue risposte.
             * Serve un array di veri e falsi, perche le righe di Client_Answers non
             * sono mai vuote: Java le crea già con 6 posizioni vuote dentro.
             */
            boolean[] Risposta_Ricevuta = new boolean[Client_Handler_Class_List.length];

            // Manda la lettera a tutti.
            System.out.println("lettera: " + Chosen_Letter);
            Send_To_All_Clients(Client_Handler_Class_List, Chosen_Letter);

            // Le domande del gioco.
            Client_Questions[0] = "Nomi";
            Client_Questions[1] = "Cose";
            Client_Questions[2] = "Citta";
            Client_Questions[3] = "Animali";
            Client_Questions[4] = "Lavori";
            Client_Questions[5] = "Persone famose";

            // Manda le domande. Ogni domanda inizia con il suo numero, da 0 a 5.
            for(int i = 0; i < Client_Questions.length; i++){
                Send_To_All_Clients(Client_Handler_Class_List, Integer.toString(i) + Client_Questions[i]);
            }

            boolean A_Client_Answered = false;
            boolean Always_True = true;

            // Aspetta che almeno un client abbia mandato le risposte.
            // Appena uno risponde, avvisa tutti: da quel momento il tempo scorre.
            while(Always_True){
                if(A_Client_Answered){
                    System.out.println("A client answered");
                    break;
                }
                else{
                    for(int i = 0; i < Client_Handler_Class_List.length; i++){
                        Received_String = Client_Handler_Class_List[i].Get_Input();
                        if(Is_Answer_String(Received_String, 6)){
                            System.out.println("Client " + i + " says " + Received_String);
                            Client_Answers[i] = Received_String.split(Client_Handler_Class_List[0].New_Line_Divider_Symbol);
                            Risposta_Ricevuta[i] = true;
                            A_Client_Answered = true;
                            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].A_Client_Answered_Msg);
                        }
                    }
                }
            }

            /*
             * CORREZIONE 1: la finestra per le risposte.
             *
             * Prima il server faceva dormire un solo secondo, poi leggeva le risposte
             * di tutti. Un secondo è troppo poco: chi scriveva con calma restava fuori
             * e la partita si rompeva.
             *
             * Adesso il server aspetta fino a 10 secondi. Ogni 100 millisecondi
             * riguarda tutti i client e prende le risposte di chi le ha mandate.
             * Se il tempo finisce, i client che non hanno risposto prendono 6
             * risposte vuote, cosi il resto del codice trova sempre una stringa.
             */
            final long TEMPO_MASSIMO_PER_RISPONDERE = 10000;
            final long ATTESA_TRA_UN_CONTROLLO = 100;
            long Inizio_Attesa = System.currentTimeMillis();

            while(true){
                boolean Tutti_Hanno_Risposto = true;

                for(int i = 0; i < Client_Handler_Class_List.length; i++){
                    if(!Risposta_Ricevuta[i]){
                        String Ricevuto = Client_Handler_Class_List[i].Get_Input();
                        if(Is_Answer_String(Ricevuto, 6)){
                            Client_Answers[i] = Ricevuto.split(Client_Handler_Class_List[0].New_Line_Divider_Symbol);
                            Risposta_Ricevuta[i] = true;
                        }
                        else{
                            Tutti_Hanno_Risposto = false;
                        }
                    }
                }

                if(Tutti_Hanno_Risposto){
                    break;
                }

                if(System.currentTimeMillis() - Inizio_Attesa > TEMPO_MASSIMO_PER_RISPONDERE){
                    System.out.println("[Tempo scaduto: qualcuno non ha risposto]");
                    for(int i = 0; i < Client_Handler_Class_List.length; i++){
                        if(!Risposta_Ricevuta[i]){
                            Client_Answers[i] = new String[]{"-", "-", "-", "-", "-", "-"};
                        }
                    }
                    break;
                }

                TimeUnit.MILLISECONDS.sleep(ATTESA_TRA_UN_CONTROLLO);
            }

            // Il tempo delle risposte è finito: avvisa tutti.
            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].Show_Client_Answers_Msg);

            /*
             * Adesso manda a tutti le risposte di tutti.
             * La stringa è fatta cosi: il numero della domanda e poi la risposta,
             * unite dalla tilde. Un esempio con due giocatori:
             * 0Roma~1Penne~2Milano~0Roma~1Radio~2Roma
             */
            String All_Answers = "";
            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for(int j = 0; j < Client_Answers[0].length; j++){
                    All_Answers = All_Answers + Client_Handler_Class_List[0].New_Line_Divider_Symbol + j + Client_Answers[i][j];
                }
            }
            All_Answers = All_Answers.replaceFirst(Client_Handler_Class_List[0].New_Line_Divider_Symbol, "");

            System.out.println(All_Answers);
            Send_To_All_Clients(Client_Handler_Class_List,All_Answers);


            // FASE 3: i giudizi.
            // Ogni client manda un giudizio per ogni risposta di ogni giocatore.
            A_Client_Answered = false;

            /*
             * Client_Judgments[i][j] conta quanti voti a favore ha preso la risposta
             * del client i alla domanda j.
             */
            int[][] Client_Judgments = new int[Client_Handler_Class_List.length][6];
            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for(int j = 0; j < Client_Judgments[0].length; j++){
                    Client_Judgments[i][j] = 0;
                }
            }

            String[] Temporary_Buffer = new String[6];

            // Already_Know_Judgment[i] dice se abbiamo già il giudizio del client i.
            boolean[] Already_Know_Judgment = new boolean[Client_Handler_Class_List.length];

            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for(int j = 0; j < Client_Judgments[0].length; j++){
                    Already_Know_Judgment[i] = false;
                }
            }

            boolean All_Clients_Judged = false;
            boolean Bad_input = false;

            while(!All_Clients_Judged){
                for(int i = 0; i < Client_Handler_Class_List.length; i++){
                    Received_String = Client_Handler_Class_List[i].Get_Input();

                    if(Received_String != null && !Received_String.equals("") && !Already_Know_Judgment[i]){
                        // Un giudizio è formato da tre cifre: client giudicato,
                        // domanda e voto. Per esempio 010 vuol dire "non accetto
                        // la risposta alla domanda 1 del client 0".
                        System.out.println("ho ricevuto da client " + Received_String);
                        Temporary_Buffer = Received_String.split(Client_Handler_Class_List[i].New_Line_Divider_Symbol);

                        Bad_input = false;

                        /*
                         * CORREZIONE 2: il controllo dei voti.
                         *
                         * Prima il server accettava la stringa dei voti solo se era
                         * lunga esattamente 23 caratteri. Ventitre va bene per un solo
                         * giocatore: 6 giudizi da 3 cifre, piu 5 tilde, fanno 23.
                         * Con due giocatori i giudizi sono 12, quindi la stringa è di 47
                         * caratteri, e il server la scartava per sempre.
                         *
                         * Adesso la lunghezza giusta si calcola dal numero di giocatori.
                         * Un giudizio è sempre di 3 caratteri, e le tilde sono una in meno
                         * dei giudizi.
                         */
                        int Giudizi_Attesi = Client_Handler_Class_List.length * 6;
                        int Lunghezza_Attesa = (Giudizi_Attesi * 3) + (Giudizi_Attesi - 1);

                        if(Received_String.length() != Lunghezza_Attesa || Temporary_Buffer.length != Giudizi_Attesi){
                            Bad_input = true;
                        }

                        // Ogni pezzo deve avere 3 cifre, e i due numeri devono stare
                        // dentro le liste, altrimenti il server andrebbe fuori posto.
                        if(!Bad_input){
                            for(int j = 0; j < Temporary_Buffer.length; j++){
                                String Pezzo = Temporary_Buffer[j];
                                if(Pezzo.length() != 3){
                                    Bad_input = true;
                                    break;
                                }
                                if(!Character.isDigit(Pezzo.charAt(0)) || !Character.isDigit(Pezzo.charAt(1)) || !Character.isDigit(Pezzo.charAt(2))){
                                    Bad_input = true;
                                    break;
                                }
                                int Client_Giudicato = Character.getNumericValue(Pezzo.charAt(0));
                                int Domanda = Character.getNumericValue(Pezzo.charAt(1));
                                if(Client_Giudicato >= Client_Handler_Class_List.length || Domanda >= 6){
                                    Bad_input = true;
                                    break;
                                }
                            }
                        }

                        if(!Bad_input){
                            for(int j = 0; j < Temporary_Buffer.length; j++){
                                // Somma i voti: se due client accettano la risposta j
                                // del client i, Client_Judgments[i][j] diventa 2.
                                Client_Judgments[Integer.parseInt(Character.toString(Temporary_Buffer[j].charAt(0)))][Integer.parseInt(Character.toString(Temporary_Buffer[j].charAt(1)))] += Integer.parseInt(Character.toString(Temporary_Buffer[j].charAt(2)));
                            }
                            Already_Know_Judgment[i] = true;
                        }
                    }
                }

                // Controlla se abbiamo i giudizi di tutti.
                All_Clients_Judged = true;
                for(int i = 0; i < Already_Know_Judgment.length; i++){
                    if(!Already_Know_Judgment[i]){
                        All_Clients_Judged = false;
                        break;
                    }
                }

            }

            // I giudizi ci sono tutti.
            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].All_Clients_Judged_Msg);

            // FASE 4: i punti e la classifica.
            int[] Client_Points = new int[Client_Handler_Class_List.length];

            for (int i = 0; i < Client_Points.length; i++) {
                Client_Points[i] = 0;
            }

            /*
             * Una risposta vale un punto se la accetta almeno metà dei giocatori,
             * arrotondando per eccesso. Con 3 giocatori servono 2 voti a favore.
             */
            int Minimum_Positive_Judgements = 0;
            if(Client_Handler_Class_List.length % 2 == 0){
                Minimum_Positive_Judgements = Client_Handler_Class_List.length/2;
            }
            else{
                Minimum_Positive_Judgements = Client_Handler_Class_List.length/2 + 1;
            }

            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for (int j = 0; j < Client_Answers[0].length; j++){
                    if(Client_Judgments[i][j] >= Minimum_Positive_Judgements){
                        Client_Points[i] += 1;
                    }
                }
            }

            // Cerca chi ha piu punti e prepara la classifica da mandare.
            String Leaderboard = "";
            int Current_Winner = 0;
            for(int i = 0; i < Client_Points.length; i++) {
                for(int j = 0; j < Client_Points.length; j++) {
                    if(!Leaderboard.contains(Integer.toString(Current_Winner)) && Client_Points[j] > Client_Points[Current_Winner]){
                        Current_Winner = j;
                    }
                    Leaderboard = Leaderboard + Client_Handler_Class_List[0].New_Line_Divider_Symbol + Current_Winner;
                }
            }
            Leaderboard = Leaderboard.replaceFirst(Client_Handler_Class_List[0].New_Line_Divider_Symbol, "");

            System.out.println("La classifica è " + Leaderboard);

            Send_To_All_Clients(Client_Handler_Class_List, Leaderboard);

            /*
             * La partita è finita. Il server resta acceso, perche i client stanno
             * ancora leggendo la classifica.
             * Prima qui c'era un ciclo vuoto che usava tutta la CPU, adesso dorme
             * un secondo per ogni giro.
             */
            while (true) {
                TimeUnit.SECONDS.sleep(1);
            }



        }

        catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        catch (IOException e){
            throw new RuntimeException(e);
        }
    }
}
