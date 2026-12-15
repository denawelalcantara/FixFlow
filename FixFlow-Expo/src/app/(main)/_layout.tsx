import { Stack } from "expo-router";
import { useLocalNotifications } from "../../local-notifications";
import { useSession } from "../../session";
import { colors } from "../../ui";

export default function MainLayout() {
  const { state } = useSession();
  useLocalNotifications(state.status === "signedIn" ? state.session.user.id : undefined);

  return <Stack screenOptions={{ headerTintColor: colors.primary, headerShadowVisible: false }}>
    <Stack.Screen name="(tabs)" options={{ headerShown: false }} />
    <Stack.Screen name="service/[id]" options={{ title: "Detalle del servicio" }} />
    <Stack.Screen name="service/editor" options={{ title: "Formulario de servicio" }} />
    <Stack.Screen name="request/[id]" options={{ title: "Detalle de la solicitud" }} />
    <Stack.Screen name="notifications" options={{ title: "Notificaciones" }} />
  </Stack>;
}
