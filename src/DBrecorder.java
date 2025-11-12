import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.ArrayList;

public class DBrecorder {
	public static void fromSourceToDB(String fileName, String sourceType){
		ArrayList<String> keys = new ArrayList<>();
		ArrayList<String> values = new ArrayList<>();
		int cont;

		/* reading phase */
		
		if (sourceType.equals("file")) {

			FileReader fin;
			try { fin = new FileReader(fileName);}
			catch (IOException e) {
                manageError("Error opening "+fileName, e);
				return;
			}
			
			try {
				cont = 0;
				BufferedReader br = new BufferedReader(fin);
                fieldFiller(keys,values, br);
			}
			catch (IOException e){
				manageError("Error reading "+fileName, e);
				return;
			}

		}
		else if (sourceType.equals("net")) {
			Socket s;
			try {
				s = new Socket(fileName.substring(
                        0,
                        fileName.indexOf(':')),
                        Integer.parseInt(fileName.substring(
                                fileName.indexOf(':')+1)
                        )
                );
			} 
			catch (Exception e) {
                manageError("Error in socket "+fileName, e);
				return;
			}

			try {
				cont = 0;
				BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                fieldFiller(keys,values, br);
				s.close();
			}
			catch (Exception e){
                manageError("Error in socket "+fileName, e);
				return;
			}

		}
		else {
			System.err.println("Unknown fileName");
			return;
		}
		
		/* recording phase */
		String urlDB="jdbc:sqlite:db1.db";
		String user="mas";
		String pwd="mas";
		Statement stmt;
		//ResultSet rs;
		String stringSql;
		int res;
		
		try { 
			/* connect to the DBMS */
			Class.forName("org.sqlite.JDBC");
			Connection con = DriverManager.getConnection(urlDB, user, pwd);
			/* create the DB table if not exist */
			stringSql = "CREATE TABLE IF NOT EXISTS tab1 (key text, value text);";
			System.out.println(stringSql);
			stmt = con.createStatement();
			res = stmt.executeUpdate(stringSql);
			System.out.println("Returned: " + res);
			con.close();

			/* add the couples to the DB */
			con = DriverManager.getConnection(urlDB, user, pwd);
			
			for (int i=0; i< cont; i++) {
				/* SQL command */
				stringSql = "INSERT INTO tab1 VALUES (\""+ keys.get(i) +"\", \""+ values.get(i) +"\");";
				System.out.println(stringSql);
				stmt = con.createStatement();
				res = stmt.executeUpdate(stringSql);
				System.out.println("Returned: " + res);

			}
			con.close();
					
		} catch (Exception e) {
            manageError("Error", e);
		}		

	}

    private static void fieldFiller(ArrayList<String> keys, ArrayList<String> values, BufferedReader br) throws IOException {
        String line;
        int cont = 0;
        while((line = br.readLine()) != null){
            keys.set(cont, line.substring(0, line.indexOf(' ')));
            values.set(cont, line.substring(line.indexOf(' ') + 1));
            cont++;
        }
    }



    private static void manageError(String myError, Exception e){
        System.err.println(myError);
        System.err.println(e);
        e.printStackTrace();
    }

}
