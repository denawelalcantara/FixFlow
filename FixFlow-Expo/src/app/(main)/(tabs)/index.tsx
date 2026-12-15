import { useRouter } from "expo-router";
import { Text } from "react-native";
import { Catalog } from "../../../catalog";
import { useSession } from "../../../session";
import { Badge, Button, Card, Heading, Page, roleLabels, styles } from "../../../ui";

export default function Dashboard() {
  const { state } = useSession();
  const router = useRouter();
  if (state.status !== "signedIn") return null;
  const { user } = state.session;
  const provider = user.role === "SERVICE_PROVIDER";
  return <Page>
    <Card>
      <Badge label={roleLabels[user.role]} />
      <Text style={styles.body}>Hola, {user.fullName}</Text>
      <Heading title={provider ? "Tu actividad en FixFlow" : "¿Qué necesitas reparar hoy?"} />
      {provider && <>
        <Button label="Publicar nuevo servicio" variant="accent" onPress={() => router.push("/service/editor")} />
        <Button label="Ver solicitudes recibidas" variant="outline" onPress={() => router.push("/requests")} />
      </>}
    </Card>
    {!provider && <Catalog preview />}
  </Page>;
}
