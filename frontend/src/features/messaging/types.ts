export type ThreadStatus = "OPEN" | "ARCHIVED";

export interface MessageThreadResponse {
  id: string;
  rideOfferId: string;
  otherParticipantId: string;
  otherParticipantName: string;
  otherParticipantAvatarUrl: string | null;
  status: ThreadStatus;
  lastMessageAt: string | null;
  createdAt: string;
  unreadCount: number;
}

export interface MessageResponse {
  id: string;
  threadId: string;
  senderId: string | null;
  senderDisplayName: string | null;
  system: boolean;
  body: string;
  createdAt: string;
}
