import { useRouter } from "expo-router";
import { useRef, useState } from "react";
import { Pressable, Text, View } from "react-native";
import { errorMessage, type Role } from "./api";
import { useSession } from "./session";
import { Alert, Brand, Button, colors, Field, Heading, Icon, Page, styles } from "./ui";

export function AuthForm({ creating }: { creating: boolean }) {
  const { login, register } = useSession();
  const router = useRouter();
  const [fullName, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [visible, setVisible] = useState(false);
  const [role, setRole] = useState<Role>("REQUESTER");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const submitting = useRef(false);

  async function submit() {
    if (submitting.current) return;
    if (creating && !fullName.trim()) { setError("Ingresa tu nombre completo."); return; }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) { setError("Ingresa un correo electrónico válido."); return; }
    if (password.length < (creating ? 6 : 1)) {
      setError(creating ? "La contraseña debe tener al menos seis caracteres." : "Ingresa tu contraseña.");
      return;
    }
    submitting.current = true;
    setBusy(true);
    setError("");
    try {
      const credentials = { email: email.trim(), password };
      if (creating) await register({ ...credentials, fullName: fullName.trim(), role });
      else await login(credentials);
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      submitting.current = false;
      setBusy(false);
    }
  }

  const title = creating ? "Crear cuenta" : "Iniciar sesión";
  return <Page>
    <Brand />
    <Heading title={creating ? "Únete a FixFlow" : title} subtitle={creating ? "Completa tus datos y elige cómo usarás la app." : "Ingresa con tu correo para gestionar tus servicios y solicitudes."} />
    {error !== "" && <Alert message={error} />}
    {creating && <Field label="Nombre completo" value={fullName} onChangeText={setName} autoComplete="name" maxLength={120} />}
    <Field label="Correo electrónico" value={email} onChangeText={setEmail} keyboardType="email-address"
      autoCapitalize="none" autoCorrect={false} autoComplete="email" maxLength={254} />
    <Field label="Contraseña" value={password} onChangeText={setPassword} secureTextEntry={!visible}
      autoComplete={creating ? "new-password" : "current-password"} maxLength={128} />
    <Pressable accessibilityRole="button" onPress={() => setVisible(!visible)} style={{ minHeight: 44, justifyContent: "center", alignSelf: "flex-start" }}>
      <Text style={[styles.label, { color: colors.primary }]}>{visible ? "Ocultar contraseña" : "Mostrar contraseña"}</Text>
    </Pressable>
    {creating && <View style={{ gap: 8 }}>
      <Text style={styles.label}>Elige tu rol</Text>
      {(["REQUESTER", "SERVICE_PROVIDER"] as const).map((item) => (
        <Pressable key={item} accessibilityRole="radio" accessibilityState={{ checked: role === item }}
          style={[styles.card, styles.between, role === item && { borderColor: colors.primary, backgroundColor: colors.tint }]}
          onPress={() => setRole(item)}>
          <Text style={styles.cardTitle}>{item === "REQUESTER" ? "Necesito un servicio" : "Ofrezco servicios"}</Text>
          <Icon name={role === item ? "radiobox-marked" : "radiobox-blank"} />
        </Pressable>
      ))}
    </View>}
    <Button label={title} variant={creating ? "accent" : "primary"} busy={busy} onPress={() => void submit()} />
    <Button label={creating ? "Ya tengo cuenta" : "Crear una cuenta"} variant="outline" busy={busy}
      onPress={() => router.replace(creating ? "/login" : "/register")} />
  </Page>;
}
