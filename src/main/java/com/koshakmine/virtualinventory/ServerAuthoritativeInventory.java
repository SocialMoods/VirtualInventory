package com.koshakmine.virtualinventory;

import cn.nukkit.Player;
import cn.nukkit.item.Item;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

final class ServerAuthoritativeInventory {

    private static final Api API = findApi();

    public static boolean isEnabled(Player player) {
        if (API == null || player == null) {
            return false;
        }
        try {
            return (boolean) API.isEnabled().invokeExact(player);
        } catch (Throwable e) {
            throw new IllegalStateException("Unable to read the authority mode", e);
        }
    }

    public static boolean hasStackId(Item item) {
        try {
            return (int) API.getStackId().invokeExact(item) > 0;
        } catch (Throwable e) {
            throw new IllegalStateException("Unable to read the stack network ID", e);
        }
    }

    public static Item newStack(Item item) {
        Item copy = item.clone();
        try {
            return (Item) API.assignStackId().invokeExact(copy);
        } catch (Throwable e) {
            throw new IllegalStateException("Unable to assign the stack network ID", e);
        }
    }

    // Resolve once so the plugin can also load on Lumi versions that only support CAI.
    private static Api findApi() {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        try {
            return new Api(
                    lookup.findVirtual(Player.class, "isInventoryServerAuthoritative", MethodType.methodType(boolean.class)),
                    lookup.findVirtual(Item.class, "getStackNetId", MethodType.methodType(int.class)),
                    lookup.findVirtual(Item.class, "autoAssignStackNetworkId", MethodType.methodType(Item.class)));
        } catch (NoSuchMethodException | IllegalAccessException ignored) {
            return null;
        }
    }

    private record Api(MethodHandle isEnabled, MethodHandle getStackId, MethodHandle assignStackId) {
    }
}
