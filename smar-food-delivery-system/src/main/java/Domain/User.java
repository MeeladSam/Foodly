package Domain;
import java.lang.String;

public class User {

	String name;
	
	String email;
	String password;
	
	User(String name, String email, String password){
		this.name = name;
		this.password = password;
		this.email = email;
	}
	
}
