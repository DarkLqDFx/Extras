package work.lqdfxnet.lqdfxsextras.api;

import java.lang.reflect.InvocationTargetException;

public class LqdfxsextrasAPI {

    public static final String MOD_ID = "lqdfxsextras";

    private static final InternalMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalMethods) Class.forName("work.lqdfxnet.lqdfxsextras.InternalMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
