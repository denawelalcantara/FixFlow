import { useRouter } from "expo-router";
import { useRef, useState } from "react";
import { Pressable, Text, View } from "react-native";
import { errorMessage, type AppNotification } from "../../api";
import { requestNotificationPermission } from "../../local-notifications";
import { useResource } from "../../resource";
import { useSession } from "../../session";
import { Alert, Badge, Body, Button, Card, displayDate, Heading, Icon, Loading, Page, styles } from "../../ui";

export default function Notifications() {
  const router = useRouter();
  const { request, state: auth } = useSession();
  const { state, reload } = useResource<AppNotification[]>("/notifications");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [permissionMessage, setPermissionMessage] = useState("");
  const saving = useRef(false);

  async function markRead(item?: AppNotification) {
    if (saving.current) return;
    saving.current = true;
    setBusy(true);
    setError("");
    try {
      if (item === undefined || !item.readAt) {
        const path = item ? `/${encodeURIComponent(item.id)}/read` : "/read-all";
        await request(`/notifications${path}`, { method: "PATCH" });
      }
      if (item?.requestId) router.push({ pathname: "/request/[id]", params: { id: item.requestId } });
      else if (item && auth.status === "signedIn" && auth.session.user.role === "SERVICE_PROVIDER") router.push("/catalog");
      else reload();
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      saving.current = false;
      setBusy(false);
    }
  }

  return <Page>
    <Heading title="Notificaciones" subtitle="Revisa las novedades de tus servicios y solicitudes." />
    {permissionMessage ? <Body>{permissionMessage}</Body> : <Button label="Activar avisos en este dispositivo" variant="outline"
      onPress={() => void requestNotificationPermission().then(
        (granted) => setPermissionMessage(granted ? "Avisos activados mientras usas la app." : "Puedes permitir los avisos desde los ajustes del dispositivo."),
        () => setPermissionMessage("No pudimos activar los avisos. La bandeja sigue disponible."),
      )} />}
    {error !== "" && <Alert message={error} />}
    {state.status === "loading" && <Loading />}
    {state.status === "error" && <Alert message={state.message} />}
    <Button label={state.status === "error" ? "Reintentar" : "Actualizar"} variant="outline" busy={busy} onPress={reload} />
    {state.status === "ready" && <>
      {state.data.some((item) => !item.readAt) && <Button label="Marcar todas como leídas" variant="outline" busy={busy}
        onPress={() => void markRead()} />}
      {state.data.length === 0 && <Card><Icon name="bell-outline" /><Body>No tienes notificaciones.</Body></Card>}
      {state.data.map((item) => <Pressable key={item.id} accessibilityRole="button"
        disabled={busy} onPress={() => void markRead(item)}>
        <Card>
          <View style={styles.between}><Text style={styles.cardTitle}>{item.title}</Text>{!item.readAt && <Badge label="Nueva" />}</View>
          <Body>{item.message}</Body>
          <Body>{displayDate(item.createdAt)}</Body>
        </Card>
      </Pressable>)}
    </>}
  </Page>;
}
