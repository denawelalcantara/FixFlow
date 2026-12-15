import { Stack } from "expo-router";
import { StatusBar } from "expo-status-bar";
import { useState } from "react";
import { SessionProvider, useSession } from "../session";
import { Alert, Button, colors, Loading, Page } from "../ui";

function Navigation() {
  const { state, restore, logout } = useSession();
  const [clearError, setClearError] = useState("");
  if (state.status === "loading") return <Page><Loading /></Page>;
  if (state.status === "unavailable") return <Page>
    <Alert message={state.message} />
    {clearError !== "" && <Alert message={clearError} />}
    <Button label="Reintentar" onPress={() => void restore()} />
    <Button label="Cerrar sesión en este dispositivo" variant="outline"
      onPress={() => void logout().catch(() => setClearError("No pudimos quitar la sesión guardada."))} />
  </Page>;

  return <Stack screenOptions={{ headerTintColor: colors.primary, headerShadowVisible: false }}>
    <Stack.Protected guard={state.status === "signedOut"}>
      <Stack.Screen name="index" options={{ headerShown: false }} />
      <Stack.Screen name="login" options={{ title: "Iniciar sesión" }} />
      <Stack.Screen name="register" options={{ title: "Crear cuenta" }} />
    </Stack.Protected>
    <Stack.Protected guard={state.status === "signedIn"}>
      <Stack.Screen name="(main)" options={{ headerShown: false }} />
    </Stack.Protected>
  </Stack>;
}

export default function RootLayout() {
  return <SessionProvider>
    <StatusBar style="dark" />
    <Navigation />
  </SessionProvider>;
}
