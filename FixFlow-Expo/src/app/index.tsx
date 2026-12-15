import { useRouter } from "expo-router";
import { StatusBar } from "expo-status-bar";
import { ScrollView, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Brand, Button, colors, Icon } from "../ui";

export default function Welcome() {
  const router = useRouter();
  return <SafeAreaView style={welcome.screen}>
    <StatusBar style="light" />
    <ScrollView contentContainerStyle={welcome.content}>
      <Brand light />
      <View style={welcome.intro}>
        <View style={welcome.illustration}>
          <Icon name="tools" size={62} color={colors.white} />
        </View>
        <Text style={welcome.kicker}>SERVICIOS TÉCNICOS</Text>
        <Text accessibilityRole="header" style={welcome.title}>Servicios técnicos confiables, en un solo flujo.</Text>
        <Text style={welcome.body}>Encuentra a quien lo pueda reparar y sigue el avance de tu solicitud desde un mismo lugar.</Text>
      </View>
      <View style={welcome.actions}>
        <Button label="Iniciar sesión" variant="accent" onPress={() => router.push("/login")} />
        <Button label="Crear cuenta" variant="outline" onPress={() => router.push("/register")} />
      </View>
    </ScrollView>
  </SafeAreaView>;
}

const welcome = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.primary },
  content: { flexGrow: 1, padding: 24, gap: 32, justifyContent: "space-between", width: "100%", maxWidth: 560, alignSelf: "center" },
  intro: { gap: 14 },
  illustration: { width: 112, height: 112, borderRadius: 30, backgroundColor: "#226073", alignItems: "center", justifyContent: "center", marginBottom: 12 },
  kicker: { color: "#B9E6F4", fontSize: 12, fontWeight: "800", letterSpacing: 1.4 },
  title: { color: colors.white, fontSize: 38, fontWeight: "800", letterSpacing: -1.4 },
  body: { color: "#DBF2F8", fontSize: 16, lineHeight: 24 },
  actions: { gap: 10, paddingBottom: 8 },
});
