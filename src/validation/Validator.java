package validation;

public class Validator {
    public static boolean isValidName(String name) { return name!=null && name.trim().length()>=2; }
    public static boolean isValidEmail(String email) { if(email==null)return false; int at=email.indexOf("@"), dot=email.lastIndexOf("."); return at>0 && dot>at+1 && dot<email.length()-1 && email.indexOf(" ")<0; }
    public static boolean isValidSeatNumber(int number,int capacity) { return number>=1 && number<=capacity; }
    public static boolean isMenuSelection(int choice,int min,int max) { return choice==0 || (choice>=min && choice<=max); }
}
