import { Link } from "react-router-dom";

export function NotFoundPage() {
  return (
    <div className="flex flex-col items-center justify-center gap-4 py-24 text-center">
      <h1 className="text-4xl font-bold text-gray-300">404</h1>
      <Link to="/communities" className="text-brand-600 hover:underline">
        Back to ShareARide
      </Link>
    </div>
  );
}
