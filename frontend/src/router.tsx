import { createBrowserRouter, Navigate } from "react-router-dom";
import { Layout } from "./components/Layout";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { LoginPage } from "./pages/LoginPage";
import { CommunitiesPage } from "./pages/CommunitiesPage";
import { CommunityDetailPage } from "./pages/CommunityDetailPage";
import { RideOfferFormPage } from "./pages/RideOfferFormPage";
import { RideOfferDetailPage } from "./pages/RideOfferDetailPage";
import { InboxPage } from "./pages/InboxPage";
import { ThreadPage } from "./pages/ThreadPage";
import { AlertsPage } from "./pages/AlertsPage";
import { NotificationsPage } from "./pages/NotificationsPage";
import { ProfilePage } from "./pages/ProfilePage";
import { NotFoundPage } from "./pages/NotFoundPage";

export const router = createBrowserRouter([
  { path: "/login", element: <LoginPage /> },
  {
    element: <ProtectedRoute />,
    children: [
      {
        element: <Layout />,
        children: [
          { index: true, element: <Navigate to="/communities" replace /> },
          { path: "communities", element: <CommunitiesPage /> },
          { path: "communities/:communityId", element: <CommunityDetailPage /> },
          { path: "communities/:communityId/ride-offers/new", element: <RideOfferFormPage /> },
          { path: "communities/:communityId/ride-offers/:rideOfferId", element: <RideOfferDetailPage /> },
          { path: "inbox", element: <InboxPage /> },
          { path: "inbox/:threadId", element: <ThreadPage /> },
          { path: "alerts", element: <AlertsPage /> },
          { path: "notifications", element: <NotificationsPage /> },
          { path: "profile", element: <ProfilePage /> },
          { path: "*", element: <NotFoundPage /> },
        ],
      },
    ],
  },
]);
