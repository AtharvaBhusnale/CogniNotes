import { useState } from "react";
import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import api from "../api/client";
import DocumentSelect from "../components/DocumentSelect.jsx";

export default function NotesPage() {
  const [documentId, setDocumentId] = useState("");
  const [notes, setNotes] = useState("");
  const [loading, setLoading] = useState(false);

  const generate = async () => {
    setLoading(true);
    try {
      const { data } = await api.post(`/documents/${documentId}/notes`);
      setNotes(data.data.notes);
    } catch (error) {
      console.error("Failed to generate notes:", error);
    }
    setLoading(false);
  };

  return (
    <section className="space-y-5">
      <div>
        <h1 className="text-2xl font-bold">AI Notes Viewer</h1>
        <p className="text-sm text-black/60 dark:text-white/60">Generate concise markdown notes from uploaded study material.</p>
      </div>
      <div className="panel flex flex-col gap-3 rounded-md p-4 md:flex-row">
        <DocumentSelect value={documentId} onChange={setDocumentId} />
        <button className="btn-primary" disabled={!documentId || loading} onClick={generate}>
          {loading ? "Generating..." : "Generate notes"}
        </button>
      </div>
      <article className="panel rounded-md p-6 min-h-80">
        {notes ? (
          <div className="prose dark:prose-invert max-w-none prose-sm sm:prose-base">
            <ReactMarkdown
              remarkPlugins={[remarkGfm]}
              components={{
                h1: ({node, ...props}) => <h1 className="text-3xl font-bold mt-6 mb-4 text-mint" {...props} />,
                h2: ({node, ...props}) => <h2 className="text-2xl font-bold mt-5 mb-3 text-mint/90" {...props} />,
                h3: ({node, ...props}) => <h3 className="text-xl font-bold mt-4 mb-2 text-mint/80" {...props} />,
                h4: ({node, ...props}) => <h4 className="text-lg font-bold mt-3 mb-2" {...props} />,
                p: ({node, ...props}) => <p className="mb-3 leading-7 text-black/80 dark:text-white/80" {...props} />,
                ul: ({node, ...props}) => <ul className="list-disc list-inside mb-3 ml-2 space-y-2" {...props} />,
                ol: ({node, ...props}) => <ol className="list-decimal list-inside mb-3 ml-2 space-y-2" {...props} />,
                li: ({node, ...props}) => <li className="text-black/80 dark:text-white/80" {...props} />,
                strong: ({node, ...props}) => <strong className="font-bold text-mint" {...props} />,
                em: ({node, ...props}) => <em className="italic text-black/70 dark:text-white/70" {...props} />,
                code: ({node, ...props}) => <code className="bg-black/5 dark:bg-white/5 px-2 py-1 rounded text-sm font-mono" {...props} />,
                pre: ({node, ...props}) => <pre className="bg-black/5 dark:bg-white/10 p-4 rounded-md mb-3 overflow-x-auto" {...props} />,
                blockquote: ({node, ...props}) => <blockquote className="border-l-4 border-mint pl-4 py-2 mb-3 italic text-black/70 dark:text-white/70" {...props} />,
                hr: ({node, ...props}) => <hr className="my-6 border-black/10 dark:border-white/10" {...props} />,
              }}
            >
              {notes}
            </ReactMarkdown>
          </div>
        ) : (
          <p className="text-black/60 dark:text-white/60 text-center py-10">Generated notes will appear here.</p>
        )}
      </article>
    </section>
  );
}
