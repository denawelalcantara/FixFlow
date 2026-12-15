import { Catalog } from "../../../catalog";
import { useSession } from "../../../session";
import { Page } from "../../../ui";

export default function CatalogTab() {
  const { state } = useSession();
  return <Page><Catalog own={state.status === "signedIn" && state.session.user.role === "SERVICE_PROVIDER"} /></Page>;
}
