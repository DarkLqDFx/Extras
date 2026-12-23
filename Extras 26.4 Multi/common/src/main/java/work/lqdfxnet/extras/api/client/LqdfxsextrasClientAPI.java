package work.lqdfxnet.lqdfxsextras.api.client;

import java.lang.reflect.InvocationTargetException;

public class LqdfxsextrasClientAPI {

    private static final InternalClientMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalClientMethods) Class.forName("work.lqdfxnet.lqdfxsextras.client.InternalClientMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
