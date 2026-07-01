import { FileText, Image, Trash2, UploadCloud } from "lucide-react";
import { useEffect, useState } from "react";
import api from "../api/client";

function getApiErrorMessage(error, fallback) {
  const data = error.response?.data;
  if (typeof data === "string") return data;
  if (data?.message) return data.message;
  return error.message || fallback;
}

export default function DocumentsPage() {
  const [documents, setDocuments] = useState([]);
  const [files, setFiles] = useState([]);
  const [category, setCategory] = useState("General");
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [loading, setLoading] = useState(false);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState("");

  const load = () => api.get("/documents").then(({ data }) => setDocuments(data.data.content || []));
  useEffect(() => { load(); }, []);

  const upload = async (event) => {
    event.preventDefault();
    if (files.length === 0) return;
    setLoading(true);
    setError("");
    try {
      const form = new FormData();
      files.forEach((file) => {
        form.append("files", file);
      });
      form.append("category", category);
      await api.post("/documents/upload", form, { timeout: 120000 });
      setFiles([]);
      setCategory("General");
      await load();
    } catch (ex) {
      setError(getApiErrorMessage(ex, "Upload failed. Check backend logs."));
    } finally {
      setLoading(false);
    }
  };

  const deleteDocument = async (documentId) => {
    const confirmed = window.confirm("Delete this item from your library?");
    if (!confirmed) return;
    setDeletingId(documentId);
    setError("");
    try {
      await api.delete(`/documents/${documentId}`);
      await load();
    } catch (ex) {
      setError(getApiErrorMessage(ex, "Delete failed. Check backend logs."));
    } finally {
      setDeletingId(null);
    }
  };

  const categories = ["All", ...Array.from(new Set(documents.map((doc) => doc.category || "General"))).sort()];
  const visibleDocuments = selectedCategory === "All"
    ? documents
    : documents.filter((doc) => (doc.category || "General") === selectedCategory);

  return (
    <section className="grid gap-6 lg:grid-cols-[380px_1fr]">
      <form onSubmit={upload} className="panel rounded-md p-5">
        <h1 className="text-xl font-bold">Upload Study Material</h1>
        <p className="mt-1 text-sm text-black/60 dark:text-white/60">PDFs and images are processed into searchable study notes.</p>
        <label className="mt-6 grid cursor-pointer place-items-center rounded-md border border-dashed border-mint/50 p-8 text-center">
          <UploadCloud className="mb-3 text-mint" />
          <span className="text-sm font-semibold">
            {files.length > 0 ? `${files.length} files selected` : "Choose PDFs or images"}
          </span>
          <input className="hidden" type="file" accept="application/pdf,image/*" multiple onChange={(e) => setFiles(Array.from(e.target.files))} />
        </label>
        <label className="mt-4 block text-sm font-semibold">
          Category
          <input
            className="input mt-2"
            value={category}
            maxLength={80}
            onChange={(event) => setCategory(event.target.value)}
            placeholder="e.g. Biology diagrams, Math notes"
          />
        </label>
        {error && <p className="mt-3 rounded-md bg-coral/10 p-2 text-sm text-coral">{error}</p>}
        <button className="btn-primary mt-4 w-full" disabled={loading || files.length === 0}>{loading ? "Processing..." : "Upload and process"}</button>
      </form>
      <div className="panel rounded-md p-5">
        <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <h2 className="text-xl font-bold">Library</h2>
          <select className="input sm:max-w-56" value={selectedCategory} onChange={(event) => setSelectedCategory(event.target.value)}>
            {categories.map((name) => <option key={name} value={name}>{name}</option>)}
          </select>
        </div>
        <div className="divide-y divide-black/10 dark:divide-white/10">
          {visibleDocuments.map((doc) => {
            const TypeIcon = doc.type === "IMAGE" ? Image : FileText;
            return (
            <div key={doc.id} className="flex items-center justify-between py-3">
              <div className="flex min-w-0 items-center gap-3">
                <TypeIcon className="shrink-0 text-mint" size={18} />
                <div className="min-w-0">
                  <p className="truncate font-semibold">{doc.fileName}</p>
                  <p className="text-xs text-black/50 dark:text-white/50">{doc.category || "General"} &middot; {Math.round(doc.sizeBytes / 1024)} KB</p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <span className="rounded bg-mint/10 px-2 py-1 text-xs font-bold text-mint">{doc.status}</span>
                <button
                  className="btn-secondary px-2 py-2 text-coral"
                  disabled={deletingId === doc.id}
                  onClick={() => deleteDocument(doc.id)}
                  title="Delete item"
                  type="button"
                >
                  <Trash2 size={15} />
                </button>
              </div>
            </div>
          )})}
          {!visibleDocuments.length && <p className="py-8 text-center text-sm text-black/50 dark:text-white/50">No study material yet.</p>}
        </div>
      </div>
    </section>
  );
}
