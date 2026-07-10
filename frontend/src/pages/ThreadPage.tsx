import { useParams } from "react-router-dom";
import { ThreadView } from "../features/messaging/ThreadView";

export function ThreadPage() {
  const { threadId } = useParams();
  if (!threadId) {
    return null;
  }
  return <ThreadView threadId={threadId} />;
}
