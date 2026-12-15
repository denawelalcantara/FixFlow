import { useLocalSearchParams, useRouter } from "expo-router";
import { useRef, useState } from "react";
import { Text } from "react-native";
import { entityPath, errorMessage, type Service, type ServiceRequest } from "../../../api";
import { useResource } from "../../../resource";
import { useSession } from "../../../session";
import { Alert, Body, Button, Card, Field, Heading, Loading, Page, styles } from "../../../ui";

export default function ServiceDetail() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const { request, state: auth } = useSession();
  const { state, reload } = useResource<Service>(entityPath("services", id));
  const router = useRouter();
  const [address, setAddress] = useState("");
  const [description, setDescription] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const submitting = useRef(false);

  async function submit() {
    if (submitting.current) return;
    if (!address.trim() || !description.trim()) {
      setError("Indica la dirección y describe qué necesitas.");
      return;
    }
    submitting.current = true;
    setBusy(true);
    setError("");
    try {
      const created = await request<ServiceRequest>("/requests", {
        method: "POST", body: { serviceId: id, address: address.trim(), description: description.trim() },
      });
      router.replace({ pathname: "/request/[id]", params: { id: created.id } });
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      submitting.current = false;
      setBusy(false);
    }
  }

  return <Page>
    {state.status === "loading" && <Loading />}
    {state.status === "error" && <><Alert message={state.message} /><Button label="Reintentar" onPress={reload} /></>}
    {state.status === "ready" && <>
      <Heading title={state.data.title} subtitle={`Servicio de ${state.data.providerName}`} />
      <Card>
        <Text style={styles.cardTitle}>Descripción del servicio</Text>
        <Body>{state.data.description}</Body>
        {!!state.data.category && <Body>Categoría: {state.data.category}</Body>}
        {!!state.data.priceEstimate && <Body>Precio estimado: {state.data.priceEstimate}</Body>}
        {!!state.data.durationEstimate && <Body>Duración estimada: {state.data.durationEstimate}</Body>}
      </Card>
      {auth.status === "signedIn" && auth.session.user.role === "REQUESTER" && <>
        <Heading title="Solicitar servicio" />
        <Field label="Dirección del servicio" value={address} onChangeText={setAddress} maxLength={300} />
        <Field label="Describe lo que necesitas" multiline value={description} onChangeText={setDescription} maxLength={4000} />
        {error !== "" && <Alert message={error} />}
        <Button label="Enviar solicitud" variant="accent" busy={busy} onPress={() => void submit()} />
      </>}
    </>}
  </Page>;
}
