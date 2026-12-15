import { Tabs, useRouter } from "expo-router";
import { Pressable } from "react-native";
import { useSession } from "../../../session";
import { Brand, colors, Icon } from "../../../ui";

export default function AppTabs() {
  const { state } = useSession();
  const router = useRouter();
  const provider = state.status === "signedIn" && state.session.user.role === "SERVICE_PROVIDER";
  return <Tabs screenOptions={{
    headerTitle: () => <Brand />,
    headerShadowVisible: false,
    headerRight: () => <Pressable accessibilityLabel="Abrir notificaciones" accessibilityRole="button"
      onPress={() => router.push("/notifications")} style={{ minHeight: 48, minWidth: 52, alignItems: "center", justifyContent: "center" }}>
      <Icon name="bell-outline" />
    </Pressable>,
    tabBarActiveTintColor: colors.primary,
    tabBarInactiveTintColor: colors.muted,
  }}>
    <Tabs.Screen name="index" options={{
      title: "Inicio", tabBarIcon: ({ color, size }) => <Icon name="home-outline" color={color} size={size} />,
    }} />
    <Tabs.Screen name="catalog" options={{
      title: provider ? "Servicios" : "Catálogo",
      tabBarIcon: ({ color, size }) => <Icon name={provider ? "wrench-outline" : "magnify"} color={color} size={size} />,
    }} />
    <Tabs.Screen name="requests" options={{
      title: provider ? "Recibidas" : "Solicitudes",
      tabBarIcon: ({ color, size }) => <Icon name="clipboard-text-outline" color={color} size={size} />,
    }} />
    <Tabs.Screen name="profile" options={{
      title: "Perfil", tabBarIcon: ({ color, size }) => <Icon name="account-outline" color={color} size={size} />,
    }} />
  </Tabs>;
}
