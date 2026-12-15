import { MaterialCommunityIcons } from "@expo/vector-icons";
import type { ComponentProps, PropsWithChildren } from "react";
import {
  ActivityIndicator, KeyboardAvoidingView, Platform, Pressable, ScrollView, StyleSheet, Text, TextInput, View, type ColorValue,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import type { RequestStatus, Role } from "./api";

export const colors = {
  primary: "#0F4C5C", accent: "#A74407", background: "#F7F9FC", ink: "#0B1C30",
  muted: "#40484B", white: "#FFFFFF", border: "#DCE4E7", tint: "#DCF5FF",
  danger: "#A60715", dangerBg: "#FFE5E1", orangeTint: "#FFEDE6",
};

type IconName = ComponentProps<typeof MaterialCommunityIcons>["name"];
export function Icon({ name, size = 23, color = colors.primary }: { name: IconName; size?: number; color?: ColorValue }) {
  return <MaterialCommunityIcons name={name} size={size} color={color} />;
}

export function Page({ children }: PropsWithChildren) {
  return (
    <SafeAreaView style={styles.flex} edges={["left", "right"]}>
      <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === "ios" ? "padding" : undefined}>
        <ScrollView keyboardShouldPersistTaps="handled" contentContainerStyle={styles.page}>
          <View style={styles.column}>{children}</View>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

export function Heading({ title, subtitle }: { title: string; subtitle?: string }) {
  return <View style={styles.heading}>
    <Text accessibilityRole="header" style={styles.title}>{title}</Text>
    {subtitle && <Text style={styles.body}>{subtitle}</Text>}
  </View>;
}

export function Body({ children }: PropsWithChildren) {
  return <Text style={styles.body}>{children}</Text>;
}

export function Card({ children }: PropsWithChildren) {
  return <View style={styles.card}>{children}</View>;
}

export function Button({ label, onPress, busy, variant = "primary" }: {
  label: string; onPress: () => void; busy?: boolean; variant?: "primary" | "accent" | "outline" | "danger";
}) {
  const outline = variant === "outline";
  const tint = outline ? colors.primary : colors.white;
  return <Pressable
    accessibilityRole="button" accessibilityState={{ disabled: !!busy, busy: !!busy }} onPress={onPress} disabled={busy}
    style={({ pressed }) => [styles.button, { backgroundColor: outline ? colors.white : colors[variant] },
      outline && styles.outline, (pressed || busy) && styles.pressed]}
  >
    {busy && <ActivityIndicator color={tint} />}
    <Text style={[styles.buttonText, { color: tint }]}>{label}</Text>
  </Pressable>;
}

export function Field({ label, ...props }: ComponentProps<typeof TextInput> & { label: string }) {
  return <View style={styles.fieldGroup}>
    <Text style={styles.label}>{label}</Text>
    <TextInput
      {...props}
      accessibilityLabel={props.accessibilityLabel ?? label}
      placeholderTextColor={colors.muted}
      style={[styles.field, props.multiline && styles.multiline, props.style]}
    />
  </View>;
}

export function Alert({ message }: { message: string }) {
  return <View style={styles.alert} accessibilityLiveRegion="polite">
    <Icon name="alert-circle-outline" size={21} color={colors.danger} />
    <Text style={styles.alertText}>{message}</Text>
  </View>;
}

export function Loading() {
  return <ActivityIndicator color={colors.primary} size="large" accessibilityLabel="Cargando" style={{ padding: 24 }} />;
}

export const roleLabels: Record<Role, string> = { REQUESTER: "Cliente", SERVICE_PROVIDER: "Prestador" };

const statusLabels: Record<RequestStatus, { label: string; background: string; text: string }> = {
  PENDING: { label: "Pendiente", background: colors.orangeTint, text: "#532200" },
  ACCEPTED: { label: "Aceptada", background: "#EFEFFF", text: "#001551" },
  IN_PROGRESS: { label: "En progreso", background: "#F7EDFF", text: "#250059" },
  COMPLETED: { label: "Completada", background: "#E6F9EC", text: "#00210A" },
  REJECTED: { label: "Rechazada", background: colors.dangerBg, text: "#410002" },
  CANCELLED: { label: "Cancelada", background: "#F1F5F9", text: "#1E293B" },
};

export function Badge({ label, background = colors.tint, text = colors.primary }: {
  label: string; background?: string; text?: string;
}) {
  return <Text style={[styles.badge, { backgroundColor: background, color: text }]}>{label}</Text>;
}

export function StatusBadge({ status }: { status: RequestStatus }) {
  return <Badge {...statusLabels[status]} />;
}

export function Brand({ light = false }: { light?: boolean }) {
  const tint = light ? colors.white : colors.primary;
  return <View style={styles.brand}>
    <View style={[styles.mark, { backgroundColor: tint }]}>
      <Icon name="wrench-outline" color={light ? colors.primary : colors.white} />
    </View>
    <Text style={[styles.wordmark, { color: tint }]}>FixFlow</Text>
  </View>;
}

export function displayDate(iso: string) {
  return new Intl.DateTimeFormat("es-DO", { dateStyle: "medium" }).format(new Date(iso));
}

export const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  page: { padding: 20, paddingBottom: 36, alignItems: "center" },
  column: { width: "100%", maxWidth: 560, gap: 16 },
  heading: { gap: 5 },
  title: { color: colors.ink, fontSize: 30, fontWeight: "800", letterSpacing: -0.9 },
  body: { color: colors.muted, fontSize: 15, lineHeight: 22 },
  label: { color: colors.ink, fontSize: 14, fontWeight: "700" },
  cardTitle: { color: colors.ink, fontSize: 17, fontWeight: "700" },
  card: { backgroundColor: colors.white, borderRadius: 16, borderWidth: 1, borderColor: colors.border, padding: 16, gap: 10 },
  button: { minHeight: 48, borderRadius: 12, alignItems: "center", justifyContent: "center", padding: 12, flexDirection: "row", gap: 8 },
  buttonText: { fontSize: 15, fontWeight: "700", textAlign: "center" },
  outline: { borderWidth: 1, borderColor: colors.border },
  pressed: { opacity: 0.72 },
  fieldGroup: { gap: 6 },
  field: { backgroundColor: colors.white, borderRadius: 12, borderWidth: 1, borderColor: "#8A9BA1", padding: 12, minHeight: 48, color: colors.ink, fontSize: 16 },
  multiline: { minHeight: 100, textAlignVertical: "top" },
  alert: { backgroundColor: colors.dangerBg, padding: 12, borderRadius: 12, flexDirection: "row", gap: 8 },
  alertText: { flex: 1, color: colors.danger, lineHeight: 21 },
  badge: { alignSelf: "flex-start", borderRadius: 14, paddingHorizontal: 10, paddingVertical: 4, overflow: "hidden", fontSize: 12, fontWeight: "700" },
  brand: { flexDirection: "row", alignItems: "center", gap: 9 },
  mark: { borderRadius: 10, width: 38, height: 38, alignItems: "center", justifyContent: "center" },
  wordmark: { fontSize: 23, fontWeight: "800", letterSpacing: -0.8 },
  between: { flexDirection: "row", alignItems: "center", justifyContent: "space-between", gap: 10, flexWrap: "wrap" },
});
