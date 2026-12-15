import * as Notifications from "expo-notifications";
import { useRouter } from "expo-router";
import * as SecureStore from "expo-secure-store";
import { useEffect } from "react";
import { AppState, Platform } from "react-native";
import type { AppNotification } from "./api";
import { useSession } from "./session";

const channelId = "fixflow-activity";
type Cursor = { at: string; ids: string[] };

Notifications.setNotificationHandler({
  handleNotification: async () => ({
    shouldShowBanner: true,
    shouldShowList: true,
    shouldPlaySound: false,
    shouldSetBadge: false,
  }),
});

export async function requestNotificationPermission() {
  if (Platform.OS === "android") {
    await Notifications.setNotificationChannelAsync(channelId, {
      name: "Actividad de FixFlow", importance: Notifications.AndroidImportance.DEFAULT,
    });
  }
  return (await Notifications.requestPermissionsAsync()).granted;
}

export function useLocalNotifications(userId: string | undefined) {
  const router = useRouter();
  const { request } = useSession();
  const response = Notifications.useLastNotificationResponse();

  useEffect(() => {
    if (!userId || !response) return;
    const data = response.notification.request.content.data;
    void Notifications.clearLastNotificationResponseAsync().catch(() => {});
    if (data?.userId !== userId || data.kind !== "fixflow-activity") return;
    if (typeof data.requestId === "string") {
      router.push({ pathname: "/request/[id]", params: { id: data.requestId } });
    } else {
      router.push("/notifications");
    }
  }, [response, router, userId]);

  useEffect(() => {
    if (!userId) return;
    const key = `fixflow.notification-cursor.${userId}`;
    let active = true;
    let running = false;
    async function sync() {
      if (!active || running || AppState.currentState !== "active") return;
      running = true;
      try {
        if (!(await Notifications.getPermissionsAsync()).granted || !active) return;
        const saved = await SecureStore.getItemAsync(key);
        const cursor: Cursor | null = saved ? JSON.parse(saved) : null;
        const inbox = await request<AppNotification[]>("/notifications");
        const newest = inbox[0]?.createdAt ?? "";
        if (!active || AppState.currentState !== "active" || (cursor && newest < cursor.at)) return;
        const items = cursor ? inbox.filter((item) => !item.readAt &&
          (item.createdAt > cursor.at || (item.createdAt === cursor.at && !cursor.ids.includes(item.id)))) : [];
        const latest = items[0];
        if (latest) {
          await Notifications.scheduleNotificationAsync({
            identifier: `fixflow-${latest.id}`,
            content: {
              title: "FixFlow",
              body: items.length === 1 ? latest.title : `Tienes ${items.length} novedades en FixFlow.`,
              data: { kind: "fixflow-activity", userId, requestId: items.length === 1 ? latest.requestId : null },
            },
            trigger: Platform.OS === "android" ? { channelId } : null,
          });
        }
        if (active) {
          const ids = inbox.filter((item) => item.createdAt === newest).map((item) => item.id);
          if (!cursor || cursor.at !== newest || ids.some((id) => !cursor.ids.includes(id))) {
            await SecureStore.setItemAsync(key, JSON.stringify({ at: newest, ids }));
          }
        }
      } catch {
        // The inbox remains available and the next foreground sync can retry.
      } finally {
        running = false;
      }
    }

    void sync();
    const state = AppState.addEventListener("change", () => void sync());
    const interval = setInterval(() => void sync(), 25_000);
    return () => {
      active = false;
      clearInterval(interval);
      state.remove();
    };
  }, [request, userId]);
}
