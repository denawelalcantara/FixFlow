import { useRouter } from "expo-router";
import { useState } from "react";
import { Pressable, ScrollView, Text, View } from "react-native";
import type { RequestStatus, ServiceRequest } from "../../../api";
import { useResource } from "../../../resource";
import { useSession } from "../../../session";
import { Alert, Body, Button, Card, colors, displayDate, Heading, Icon, Loading, Page, StatusBadge, styles } from "../../../ui";

const filters: { label: string; statuses: RequestStatus[] }[] = [
  { label: "Todas", statuses: [] },
  { label: "Pendientes", statuses: ["PENDING"] },
  { label: "En curso", statuses: ["ACCEPTED", "IN_PROGRESS"] },
  { label: "Finalizadas", statuses: ["COMPLETED", "REJECTED", "CANCELLED"] },
];

export default function Requests() {
  const router = useRouter();
  const { state: auth } = useSession();
  const { state, reload } = useResource<ServiceRequest[]>("/requests");
  const [filter, setFilter] = useState(filters[0]);
  const provider = auth.status === "signedIn" && auth.session.user.role === "SERVICE_PROVIDER";
  const items = state.status === "ready" ? state.data.filter((item) => !filter.statuses.length || filter.statuses.includes(item.status)) : [];
  return <Page>
    <Heading title={provider ? "Solicitudes recibidas" : "Mis solicitudes"} subtitle="Consulta el estado de cada solicitud y su historial." />
    <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 8 }}>
      {filters.map((item) => <Pressable key={item.label} accessibilityRole="button" accessibilityState={{ selected: item === filter }}
        onPress={() => setFilter(item)}
        style={{ minHeight: 44, justifyContent: "center", borderRadius: 22, paddingHorizontal: 14,
          backgroundColor: item === filter ? colors.primary : colors.white, borderWidth: 1, borderColor: colors.border }}>
        <Text style={[styles.label, item === filter && { color: colors.white }]}>{item.label}</Text>
      </Pressable>)}
    </ScrollView>
    {state.status === "loading" && <Loading />}
    {state.status === "error" && <><Alert message={state.message} /><Button label="Reintentar" onPress={reload} /></>}
    {state.status === "ready" && items.length === 0 && <Card>
      <Icon name="inbox-outline" />
      <Text style={styles.cardTitle}>Sin solicitudes en esta vista</Text>
      <Body>Cuando haya solicitudes con este estado, aparecerán aquí.</Body>
      {!provider && <Button label="Explorar catálogo" variant="outline" onPress={() => router.push("/catalog")} />}
    </Card>}
    {items.map((item) => <Pressable key={item.id} accessibilityRole="button"
      accessibilityLabel={`Ver solicitud de ${item.serviceTitle}`}
      onPress={() => router.push({ pathname: "/request/[id]", params: { id: item.id } })}
      style={({ pressed }) => pressed && styles.pressed}>
      <Card>
        <View style={styles.between}><Text style={styles.cardTitle}>{item.serviceTitle}</Text><StatusBadge status={item.status} /></View>
        <Body>{provider ? `Cliente: ${item.requesterName}` : `Prestador: ${item.providerName}`} · {displayDate(item.createdAt)}</Body>
      </Card>
    </Pressable>)}
  </Page>;
}
