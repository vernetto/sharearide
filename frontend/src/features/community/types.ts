export type CommunityVisibility = "PUBLIC" | "PRIVATE";
export type CommunityRole = "OWNER" | "ADMIN" | "MEMBER";

export interface CommunityResponse {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  visibility: CommunityVisibility;
  inviteCode: string;
  memberCount: number;
  myRole: CommunityRole | null;
  createdAt: string;
}

export interface CommunityMemberResponse {
  userId: string;
  displayName: string;
  avatarUrl: string | null;
  role: CommunityRole;
  joinedAt: string;
}

export interface CreateCommunityInput {
  name: string;
  description?: string;
  visibility: CommunityVisibility;
}
