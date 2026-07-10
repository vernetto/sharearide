import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { useCreateCommunity } from "./api";
import type { CommunityVisibility } from "./types";

export function CreateCommunityForm({ onDone }: { onDone: () => void }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const nameId = useId();
  const descriptionId = useId();
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [visibility, setVisibility] = useState<CommunityVisibility>("PRIVATE");
  const [nameError, setNameError] = useState(false);
  const createCommunity = useCreateCommunity();

  function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (!name.trim()) {
      setNameError(true);
      return;
    }
    createCommunity.mutate(
      { name: name.trim(), description: description.trim() || undefined, visibility },
      {
        onSuccess: (community) => {
          onDone();
          navigate(`/communities/${community.id}`);
        },
      },
    );
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4 rounded-lg border border-gray-200 bg-white p-4">
      <div>
        <label htmlFor={nameId} className="block text-sm font-medium text-gray-700">
          {t("community.form.name")}
        </label>
        <input
          id={nameId}
          type="text"
          value={name}
          onChange={(event) => {
            setName(event.target.value);
            setNameError(false);
          }}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
        {nameError && <p className="mt-1 text-sm text-red-600">{t("community.form.nameRequired")}</p>}
      </div>
      <div>
        <label htmlFor={descriptionId} className="block text-sm font-medium text-gray-700">
          {t("community.form.description")}
        </label>
        <textarea
          id={descriptionId}
          value={description}
          onChange={(event) => setDescription(event.target.value)}
          placeholder={t("community.form.descriptionPlaceholder")}
          rows={2}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700">{t("community.form.visibility")}</label>
        <div className="mt-1 flex gap-4">
          <label className="flex items-center gap-2 text-sm">
            <input
              type="radio"
              checked={visibility === "PRIVATE"}
              onChange={() => setVisibility("PRIVATE")}
            />
            {t("community.private")}
          </label>
          <label className="flex items-center gap-2 text-sm">
            <input type="radio" checked={visibility === "PUBLIC"} onChange={() => setVisibility("PUBLIC")} />
            {t("community.public")}
          </label>
        </div>
      </div>
      <div className="flex justify-end gap-2">
        <button type="button" onClick={onDone} className="rounded-md px-3 py-2 text-sm text-gray-600 hover:bg-gray-100">
          {t("common.cancel")}
        </button>
        <button
          type="submit"
          disabled={createCommunity.isPending}
          className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
        >
          {createCommunity.isPending ? t("community.form.creating") : t("community.form.create")}
        </button>
      </div>
    </form>
  );
}
