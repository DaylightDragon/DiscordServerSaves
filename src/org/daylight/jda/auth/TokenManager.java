package org.daylight.jda.auth;

import java.lang.reflect.InvocationTargetException;

public class TokenManager {
    private static ITokenSupplier tokenSupplier = null;

    public static ITokenSupplier getTokenSupplier() {
        try {
            Class<?> clazz = Class.forName("org.daylight.jda.auth.SecretTokenImpl");
            tokenSupplier = (ITokenSupplier) clazz.getDeclaredConstructor().newInstance();
            return tokenSupplier;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            tokenSupplier = new PublicTokenImpl();
            return tokenSupplier;
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
