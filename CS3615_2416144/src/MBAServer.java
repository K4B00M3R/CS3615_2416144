import java.io.IOException;
import java.net.ServerSocket;

public class MBAServer {
	public static void main(String[] args) throws IOException {

		ServerSocket ServerSocket = null;
	    boolean listening = true;
	    String ServerName = "Server";
	    int ServerNumber = 4546;
	    
	    double StartValue = 1000;

	    //Create the shared object in the global scope...
	    
	    SharedMBAState ClientStateObject = new SharedMBAState(StartValue);
	    
	        
	    // Make the server socket

	    try {
	      ServerSocket = new ServerSocket(ServerNumber);
	    } catch (IOException e) {
	      System.err.println("Could not start " + ServerName + " specified port.");
	      System.exit(-1);
	    }
	    System.out.println(ServerName + " started");

	    //Got to do this in the correct order with only three clients!  Can automate this...
	    
	    while (listening){
	      new MBAServerThread(ServerSocket.accept(), "ServerThread_A", ClientStateObject).start();
	      new MBAServerThread(ServerSocket.accept(), "ServerThread_B", ClientStateObject).start();
	      new MBAServerThread(ServerSocket.accept(), "ServerThread_C", ClientStateObject).start();
	      System.out.println("New " + ServerName + " thread started.");
	    }
	    ServerSocket.close();
	  }

}
