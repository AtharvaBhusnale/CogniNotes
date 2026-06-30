import { useState } from "react";
import { AlignLeft, Eye, EyeOff, Layers, List, RotateCcw, Sparkles } from "lucide-react";
import api from "../api/client";
import DocumentSelect from "../components/DocumentSelect.jsx";

export default function FlashcardsPage() {
  const [documentId, setDocumentId] = useState("");
  const [mode, setMode] = useState("BRIEF");
  const [cards, setCards] = useState([]);
  const [revealed, setRevealed] = useState({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const generate = async () => {
    setLoading(true);
    setError("");
    setRevealed({});
    try {
      const { data } = await api.post("/flashcards/generate", { documentId: Number(documentId), mode });
      setCards(data.data);
    } catch (ex) {
      setError(ex.response?.data?.message || ex.message || "Could not generate flashcards.");
    } finally {
      setLoading(false);
    }
  };

  const toggleCard = (index) => {
    setRevealed((current) => ({ ...current, [index]: !current[index] }));
  };

  const revealAll = () => {
    setRevealed(Object.fromEntries(cards.map((_, index) => [index, true])));
  };

  const resetAll = () => {
    setRevealed({});
  };

  const revealedCount = Object.values(revealed).filter(Boolean).length;

  return (
    <section className="space-y-5">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold">Flashcards</h1>
          <p className="mt-1 text-sm text-black/55 dark:text-white/55">Turn your material into focused recall cards.</p>
        </div>
        {cards.length > 0 && (
          <div className="flex items-center gap-2 rounded-md border border-black/10 bg-white px-3 py-2 text-sm shadow-soft dark:border-white/10 dark:bg-white/5">
            <Layers size={16} className="text-mint" />
            <span className="font-bold">{revealedCount}/{cards.length}</span>
            <span className="text-black/55 dark:text-white/55">revealed</span>
          </div>
        )}
      </div>

      <div className="panel rounded-md p-4">
        <div className="grid gap-3 lg:grid-cols-[1fr_260px_180px]">
          <DocumentSelect value={documentId} onChange={setDocumentId} />
          <div className="grid grid-cols-2 gap-1 rounded-md border border-black/10 bg-black/[0.03] p-1 dark:border-white/10 dark:bg-white/5">
            <button
              className={`btn h-full px-2 ${mode === "BRIEF" ? "bg-white text-mint shadow-sm dark:bg-white/10" : "text-black/65 hover:bg-white/60 dark:text-white/65 dark:hover:bg-white/10"}`}
              onClick={() => setMode("BRIEF")}
              type="button"
            >
              <List size={15} />
              Brief
            </button>
            <button
              className={`btn h-full px-2 ${mode === "DETAILED" ? "bg-white text-mint shadow-sm dark:bg-white/10" : "text-black/65 hover:bg-white/60 dark:text-white/65 dark:hover:bg-white/10"}`}
              onClick={() => setMode("DETAILED")}
              type="button"
            >
              <AlignLeft size={15} />
              Detailed
            </button>
          </div>
          <button className="btn-primary" disabled={!documentId || loading} onClick={generate}>
            <Sparkles size={16} />
            {loading ? "Generating..." : "Generate cards"}
          </button>
        </div>
      </div>

      {error && <p className="rounded-md bg-coral/10 p-3 text-sm text-coral">{error}</p>}

      {cards.length > 0 && (
        <div className="flex flex-wrap gap-2">
          <button className="btn-secondary" onClick={revealAll} type="button">
            <Eye size={16} />
            Reveal all
          </button>
          <button className="btn-secondary" onClick={resetAll} type="button">
            <RotateCcw size={16} />
            Reset
          </button>
        </div>
      )}

      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {cards.map((card, index) => {
          const isRevealed = Boolean(revealed[index]);
          return (
            <button
              className="panel group min-h-64 rounded-md p-0 text-left transition hover:-translate-y-0.5 hover:shadow-soft"
              key={card.id || `${card.front}-${index}`}
              onClick={() => toggleCard(index)}
              type="button"
            >
              <div className="flex h-full flex-col p-5">
                <div className="flex items-start justify-between gap-3">
                  <span className="rounded-md bg-mint/10 px-2 py-1 text-xs font-bold text-mint">Card {index + 1}</span>
                  <span className="rounded-md bg-black/5 px-2 py-1 text-xs font-bold text-black/50 dark:bg-white/10 dark:text-white/55">{mode === "DETAILED" ? "Detailed" : "Brief"}</span>
                  {isRevealed ? <EyeOff size={17} className="text-black/45 dark:text-white/45" /> : <Eye size={17} className="text-black/45 dark:text-white/45" />}
                </div>
                <div className="mt-5 flex-1">
                  <p className="text-sm font-semibold uppercase tracking-wide text-black/45 dark:text-white/45">Prompt</p>
                  <p className="mt-2 text-lg font-bold leading-7">{card.front}</p>
                </div>
                <div className={`mt-5 rounded-md border p-4 transition ${isRevealed ? "border-mint/25 bg-mint/10" : "border-black/10 bg-black/[0.02] dark:border-white/10 dark:bg-white/5"}`}>
                  <div className="flex items-center gap-2 text-sm font-bold text-mint">
                    {isRevealed ? <EyeOff size={15} /> : <Eye size={15} />}
                    {isRevealed ? "Answer" : "Tap to reveal"}
                  </div>
                  {isRevealed && <p className="mt-3 text-sm leading-6 text-ink/80 dark:text-white/80">{card.back}</p>}
                </div>
              </div>
            </button>
          );
        })}
      </div>
    </section>
  );
}
