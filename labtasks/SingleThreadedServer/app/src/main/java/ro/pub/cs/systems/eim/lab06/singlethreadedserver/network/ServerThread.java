package ro.pub.cs.systems.eim.lab06.singlethreadedserver.network;

import android.util.Log;
import android.widget.EditText;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import ro.pub.cs.systems.eim.lab06.singlethreadedserver.general.Constants;
import ro.pub.cs.systems.eim.lab06.singlethreadedserver.general.Utilities;

public class ServerThread extends Thread { // SERVERUL PROPRIU ZIS

    private boolean isRunning;
    private ServerSocket serverSocket;
    private EditText serverTextEditText;

    public ServerThread(EditText serverEditText) {
        this.serverTextEditText = serverEditText;
    }

    public void startServer() {
        isRunning = true;
        start(); // apeleaza metoda run: se creeaza threadul nou, threadul nou incepe, intra in run()
        Log.v(Constants.TAG, "startServer() method invoked " + serverSocket);
    }

    public void stopServer() {
        isRunning = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "An exception has occurred: " + ioException.getMessage());
            if (Constants.DEBUG) {
                ioException.printStackTrace();
            }
        }
        Log.v(Constants.TAG, "stopServer() method invoked");
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(Constants.SERVER_PORT); // declarare + initializare cu portul
//            while (isRunning) {
//                Socket socket = serverSocket.accept(); // ia o cerere din coada -> pentru fiecare noul socket pe care comunica
//                Log.v(Constants.TAG, "Connection opened with " + socket.getInetAddress() + ":" + socket.getLocalPort());
//                // inetAddress = adr ip a clientului
//                // getLocalPort = portul serverului
//                // getPort = portul clientului
//
////                // de aici in jos -> se executa cate un thread pe rand
////                // TODO exercise 5c
////                // simulate the fact the communication routine between the server and the client takes 3 seconds
////                try {
////                    Thread.sleep(3000); // doarme / lucreaza pentru 3 secunde
////                } catch (InterruptedException interruptedException) {
////                    Log.e(Constants.TAG, interruptedException.getMessage());
////                    if (Constants.DEBUG) {
////                        interruptedException.printStackTrace();
////                    }
////                }
////
////                PrintWriter printWriter = Utilities.getWriter(socket);
////                // scriu catre client
////                printWriter.println(serverTextEditText.getText().toString());
////                socket.close(); // inchid canalul pe care l am deschis mai sus cu accept
////                Log.v(Constants.TAG, "Connection closed");
//
//                // TODO exercise 5d -> de aici in jos se executa simultan threadurile
//                // move the communication routine between the server and the client on a separate thread (each)
//
//            }
            while (isRunning) {
                Socket socket = serverSocket.accept();
                Log.v(Constants.TAG, "Connection accepted from " + socket.getInetAddress() + ":" + socket.getPort());

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            // pastreaza delay-ul de la punctul c, ca să vezi diferența
                            Thread.sleep(3000);

                            PrintWriter printWriter = Utilities.getWriter(socket);
                            printWriter.println(serverTextEditText.getText().toString());
                        } catch (Exception e) {
                            Log.e(Constants.TAG, "Client handler error: " + e.getMessage());
                            if (Constants.DEBUG) {
                                e.printStackTrace();
                            }
                        } finally {
                            try {
                                socket.close();
                            } catch (IOException e) {
                                Log.e(Constants.TAG, "Socket close error: " + e.getMessage());
                            }
                            Log.v(Constants.TAG, "Connection closed (handler thread)");
                        }
                    }
                }).start();
            }

        } catch (IOException ioException) {
            Log.e(Constants.TAG, "An exception has occurred: " + ioException.getMessage());
            if (Constants.DEBUG) {
                ioException.printStackTrace();
            }
        }
    }
}
