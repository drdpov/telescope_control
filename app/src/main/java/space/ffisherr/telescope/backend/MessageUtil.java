package space.ffisherr.telescope.backend;

public class MessageUtil {

    public static String createMessage(String command) {
        return createMessage(command, "");
    }

    public static String createMessage(String command, String parameter) {
        return "(" + command + parameter + ")";
    }

}
