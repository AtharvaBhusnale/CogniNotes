import React from "react";

export default class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { error: null };
  }

  static getDerivedStateFromError(error) {
    return { error };
  }

  componentDidCatch(error, info) {
    console.error("Frontend render error", error, info);
  }

  render() {
    if (this.state.error) {
      return (
        <main className="grid min-h-screen place-items-center bg-[#f6f8f7] p-6 text-ink">
          <section className="max-w-2xl rounded-md border border-coral/30 bg-white p-6 shadow-soft">
            <h1 className="text-xl font-bold text-coral">Frontend error</h1>
            <p className="mt-2 text-sm text-black/70">
              The app hit a render error. Open the browser console for the full stack trace.
            </p>
            <pre className="mt-4 overflow-auto rounded bg-black/5 p-3 text-xs">
              {String(this.state.error?.message || this.state.error)}
            </pre>
          </section>
        </main>
      );
    }

    return this.props.children;
  }
}
