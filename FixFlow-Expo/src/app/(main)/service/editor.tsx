import { Redirect, useLocalSearchParams, useRouter } from "expo-router";
import { useRef, useState } from "react";
import { Switch, Text } from "react-native";
import { entityPath, errorMessage, type Service, type ServiceInput } from "../../../api";
import { useResource } from "../../../resource";
import { useSession } from "../../../session";
import { Alert, Button, Card, colors, Field, Heading, Loading, Page, styles } from "../../../ui";

const fields = [
  { id: "title", label: "Título del servicio", limit: 120 },
  { id: "description", label: "Descripción completa", limit: 4000 },
  { id: "category", label: "Categoría (opcional)", limit: 80 },
  { id: "priceEstimate", label: "Precio estimado (opcional)", limit: 80 },
  { id: "durationEstimate", label: "Duración estimada (opcional)", limit: 80 },
  { id: "imageUrl", label: "URL HTTPS de la imagen (opcional)", limit: 2048 },
] as const;

function ServiceForm({ existing }: { existing?: Service }) {
  const { request } = useSession();
  const router = useRouter();
  const [values, setValues] = useState<ServiceInput>({
    title: existing?.title ?? "", description: existing?.description ?? "", category: existing?.category ?? "",
    priceEstimate: existing?.priceEstimate ?? "", durationEstimate: existing?.durationEstimate ?? "", imageUrl: existing?.imageUrl ?? "",
  });
  const [active, setActive] = useState(existing?.isActive ?? true);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const submitting = useRef(false);

  async function save() {
    if (submitting.current) return;
    if (!values.title.trim() || !values.description.trim()) {
      setError("Ingresa el título y la descripción del servicio.");
      return;
    }
    submitting.current = true;
    setBusy(true);
    setError("");
    try {
      await request<Service>(existing ? entityPath("services", existing.id) : "/services", {
        method: existing ? "PATCH" : "POST",
        body: existing ? { ...values, isActive: active } : values,
      });
      router.back();
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      submitting.current = false;
      setBusy(false);
    }
  }

  return <>
    <Heading title={existing ? "Editar servicio" : "Publicar servicio"} subtitle="Describe el trabajo que ofreces a tus clientes." />
    {fields.map(({ id, label, limit }) => <Field key={id} label={label}
      value={values[id]} onChangeText={(value) => setValues((previous) => ({ ...previous, [id]: value }))}
      multiline={id === "description"} maxLength={limit} autoCapitalize={id === "imageUrl" ? "none" : "sentences"}
      keyboardType={id === "imageUrl" ? "url" : "default"} />)}
    {existing && <Card>
      <Text style={styles.cardTitle}>Visible en el catálogo</Text>
      <Switch accessibilityLabel="Visible en el catálogo" value={active} onValueChange={setActive}
        trackColor={{ true: colors.primary }} />
    </Card>}
    {error !== "" && <Alert message={error} />}
    <Button label={existing ? "Guardar cambios" : "Publicar servicio"} variant="accent" busy={busy} onPress={() => void save()} />
  </>;
}

function ExistingService({ id }: { id: string }) {
  const { state, reload } = useResource<Service[]>("/services/mine");
  if (state.status === "loading") return <Loading />;
  if (state.status === "error") return <><Alert message={state.message} /><Button label="Reintentar" onPress={reload} /></>;
  const service = state.data.find((item) => item.id === id);
  return service ? <ServiceForm existing={service} /> : <Alert message="No encontramos ese servicio entre tus publicaciones." />;
}

export default function Editor() {
  const { id } = useLocalSearchParams<{ id?: string }>();
  const { state } = useSession();
  if (state.status !== "signedIn" || state.session.user.role !== "SERVICE_PROVIDER") return <Redirect href="/catalog" />;
  return <Page>{id ? <ExistingService id={id} /> : <ServiceForm />}</Page>;
}
