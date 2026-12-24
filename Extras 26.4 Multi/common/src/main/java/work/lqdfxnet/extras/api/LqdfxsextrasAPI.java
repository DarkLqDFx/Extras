package work.lqdfxnet.extras.api;

import java.lang.reflect.InvocationTargetException;

public class LqdfxsextrasAPI {

    public static final String MOD_ID = "lqdfxsextras";

    private static final InternalMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalMethods) Class.forName("InternalMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
