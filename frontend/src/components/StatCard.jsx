export default function StatCard({ label, value, tone = "mint" }) {
  const tones = {
    mint: "border-mint/30 text-mint",
    coral: "border-coral/30 text-coral",
    gold: "border-gold/40 text-gold"
  };
  return (
    <div className={`panel rounded-md border-l-4 ${tones[tone]} p-4`}>
      <p className="text-sm text-black/55 dark:text-white/55">{label}</p>
      <p className="mt-2 text-3xl font-bold">{value}</p>
    </div>
  );
}
