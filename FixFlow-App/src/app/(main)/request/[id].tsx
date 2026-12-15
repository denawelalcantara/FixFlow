import { useLocalSearchParams } from "expo-router";
import { useRef, useState } from "react";
import { Alert as NativeAlert, Text, View } from "react-native";
import { ApiError, entityPath, errorMessage, type HistoryEvent, type RequestAction, type RequestStatus, type ServiceRequest } from "../../../api";
import { DemoPayment } from "../../../payment";
import { useResource } from "../../../resource";
import { useSession } from "../../../session";
import { Alert, Body, Button, Card, displayDate, Heading, Loading, Page, StatusBadge, styles } from "../../../ui";

type Action = { action: RequestAction; label: string; confirm?: boolean };
const providerActions: Partial<Record<RequestStatus, Action[]>> = {
  PENDING: [{ action: "accept", label: "Aceptar solicitud" }, { action: "reject", label: "Rechazar solicitud", confirm: true }],
  ACCEPTED: [{ action: "start", label: "Iniciar trabajo" }],
  IN_PROGRESS: [{ action: "complete", label: "Completar trabajo" }],
};

export default function RequestDetail() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const path = entityPath("requests", id);
  const { state: auth, request } = useSession();
  const { state, reload } = useResource<ServiceRequest>(path);
  const { state: history, reload: reloadHistory } = useResource<HistoryEvent[]>(`${path}/history`);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const submitting = useRef(false);

  async function apply(action: RequestAction) {
    if (submitting.current) return;
    submitting.current = true;
    setBusy(true);
    setError("");
    try {
      await request(`${path}/status`, { method: "PATCH", body: { action } });
      reload();
      reloadHistory();
    } catch (failure) {
      setError(errorMessage(failure));
      if (failure instanceof ApiError && failure.status === 409) { reload(); reloadHistory(); }
    } finally {
      submitting.current = false;
      setBusy(false);
    }
  }

  function select(action: Action) {
    if (!action.confirm) { void apply(action.action); return; }
    NativeAlert.alert(action.label, "Esta acción cerrará la solicitud.", [
      { text: "Volver", style: "cancel" },
      { text: action.label, style: "destructive", onPress: () => void apply(action.action) },
    ]);
  }

  return <Page>
    {state.status === "loading" && <Loading />}
    {state.status === "error" && <><Alert message={state.message} /><Button label="Reintentar" onPress={reload} /></>}
    {state.status === "ready" && auth.status === "signedIn" && (() => {
      const item = state.data;
      const user = auth.session.user;
      const actions: Action[] = user.id === item.providerId ? providerActions[item.status] ?? []
        : user.id === item.requesterId && item.status === "PENDING"
          ? [{ action: "cancel", label: "Cancelar solicitud", confirm: true }] : [];
      return <>
        <Heading title={item.serviceTitle} subtitle={`Solicitado el ${displayDate(item.createdAt)}`} />
        <Card>
          <StatusBadge status={item.status} />
          <Text style={styles.cardTitle}>Detalles de la solicitud</Text>
          <Body>{item.description}</Body>
          {!!item.address && <Body>Dirección: {item.address}</Body>}
          <Body>Cliente: {item.requesterName}</Body>
          <Body>Prestador: {item.providerName}</Body>
        </Card>
        {error !== "" && <Alert message={error} />}
        {actions.map((action) => <Button key={action.action} label={action.label} busy={busy} onPress={() => select(action)}
          variant={action.confirm ? "danger" : "primary"} />)}
        {item.status === "COMPLETED" && <DemoPayment item={item} client={user.id === item.requesterId} onChange={reload} />}
        <Card>
          <Text style={styles.cardTitle}>Historial</Text>
          {history.status === "loading" && <Loading />}
          {history.status === "error" && <><Alert message={history.message} /><Button label="Reintentar historial" variant="outline" onPress={reloadHistory} /></>}
          {history.status === "ready" && history.data.map((event) => <View key={event.id} style={styles.between}>
            <View><Text style={styles.label}>{event.changedByName}</Text><Body>{displayDate(event.changedAt)}</Body></View>
            <StatusBadge status={event.newStatus} />
          </View>)}
        </Card>
      </>;
    })()}
  </Page>;
}
