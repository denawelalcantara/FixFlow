import { useState } from "react";
import { Text } from "react-native";
import { errorMessage } from "../../../api";
import { useSession } from "../../../session";
import { Alert, Badge, Body, Button, Card, displayDate, Heading, Page, roleLabels, styles } from "../../../ui";

export default function Profile() {
  const { state, logout } = useSession();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  if (state.status !== "signedIn") return null;
  const { user } = state.session;

  async function close() {
    setBusy(true);
    try {
      await logout();
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      setBusy(false);
    }
  }

  return <Page>
    <Heading title="Mi perfil" />
    <Card>
      <Badge label={roleLabels[user.role]} />
      <Text style={styles.cardTitle}>{user.fullName}</Text>
      <Body>{user.email}</Body>
      <Body>Cuenta creada el {displayDate(user.createdAt)}</Body>
    </Card>
    {error !== "" && <Alert message={error} />}
    <Button label="Cerrar sesión" variant="danger" busy={busy} onPress={() => void close()} />
  </Page>;
}
