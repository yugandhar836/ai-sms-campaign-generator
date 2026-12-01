import { useEffect, useState } from 'react'
import { Sparkles, Send, X, CheckCircle2, AlertCircle, RotateCcw } from 'lucide-react'
import { generateCampaign } from './services/campaignApi'

const campaignTypes = ['Promotional', 'Special Offer / Discount', 'Reminder', 'Appointment Reminder', 'Follow-up', 'Announcement', 'Event Invitation', 'Thank You']
const tones = ['Professional', 'Friendly', 'Persuasive', 'Casual', 'Urgent', 'Exciting']

function Toggle({ checked, onChange, label, description }) {
  return (
    <div className="flex items-center justify-between gap-4">
      <div>
        <p className="text-sm font-semibold text-slate-800">{label}</p>
        {description && <p className="mt-1 text-xs leading-5 text-slate-500">{description}</p>}
      </div>
      <button type="button" role="switch" aria-checked={checked} onClick={() => onChange(!checked)}
        className={`relative h-6 w-11 shrink-0 rounded-full transition ${checked ? 'bg-indigo-600' : 'bg-slate-300'}`}>
        <span className={`absolute top-1 h-4 w-4 rounded-full bg-white shadow transition ${checked ? 'left-6' : 'left-1'}`} />
      </button>
    </div>
  )
}

function Toast({ message, onClose }) {
  useEffect(() => {
    const timeout = setTimeout(onClose, 4000)
    return () => clearTimeout(timeout)
  }, [onClose])
  return (
    <div className="fixed left-1/2 top-5 z-50 flex -translate-x-1/2 items-center gap-3 rounded-xl border border-emerald-200 bg-white px-4 py-3 shadow-xl">
      <CheckCircle2 className="h-5 w-5 text-emerald-600" />
      <span className="text-sm font-semibold text-slate-800">{message}</span>
      <button aria-label="Dismiss" onClick={onClose} className="ml-2 text-slate-400 hover:text-slate-700"><X className="h-4 w-4" /></button>
    </div>
  )
}

function App() {
  const [message, setMessage] = useState('')
  const [strictLength, setStrictLength] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [prompt, setPrompt] = useState('')
  const [campaignType, setCampaignType] = useState('Promotional')
  const [tone, setTone] = useState('Friendly')
  const [includeEmojis, setIncludeEmojis] = useState(true)
  const [variants, setVariants] = useState([])
  const [generating, setGenerating] = useState(false)
  const [error, setError] = useState('')
  const [toast, setToast] = useState(false)

  const characterCount = message.length
  const overLimit = strictLength && characterCount > 1600

  function updateMessage(value) {
    setMessage(strictLength ? value.slice(0, 1600) : value)
  }

  function closeModal() {
    if (!generating) {
      setModalOpen(false)
      setError('')
    }
  }

  async function generate() {
    if (!prompt.trim()) {
      setError('Describe the campaign message you want to generate.')
      return
    }
    setGenerating(true)
    setError('')
    setVariants([])
    try {
      const response = await generateCampaign({ prompt: prompt.trim(), campaignType, tone, strictLength, includeEmojis })
      setVariants(response.variants)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to reach the backend. Make sure the Spring Boot server is running.')
    } finally {
      setGenerating(false)
    }
  }

  function selectVariant(content) {
    updateMessage(content)
    setModalOpen(false)
    setVariants([])
  }

  function submitCampaign() {
    if (!message.trim()) return
    if (overLimit) return
    setToast(true)
  }

  return (
    <div className="min-h-screen bg-[#f7f9fc]">
      {toast && <Toast message="The campaign has been submitted." onClose={() => setToast(false)} />}
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-5 py-4">
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-indigo-600 text-white shadow-sm">
              <Send className="h-4 w-4" />
            </div>
            <div>
              <div className="text-sm font-bold text-slate-900">AI Campaign Studio</div>
              <div className="mt-0.5 text-[11px] font-medium text-indigo-600">AI-powered SMS marketing</div>
            </div>
          </div>
          <span className="rounded-full border border-slate-200 bg-slate-50 px-3 py-1 text-xs font-semibold text-slate-500">Campaign Builder</span>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-5 py-10">
        <div className="mb-7">
          <h1 className="text-3xl font-bold tracking-tight text-slate-900">Create SMS Campaign</h1>
          <p className="mt-2 text-sm text-slate-500">Write your campaign message or generate engaging content using AI.</p>
        </div>

        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-[0_8px_30px_rgba(15,23,42,0.04)]">
          <div className="mb-4 flex items-center justify-between">
            <label className="text-sm font-semibold text-slate-800">SMS message</label>
            <button type="button" onClick={() => setMessage('')} disabled={!message}
              className="flex items-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-slate-800 disabled:opacity-40">
              <RotateCcw className="h-3.5 w-3.5" /> Clear
            </button>
          </div>
          <textarea value={message} onChange={(event) => updateMessage(event.target.value)}
            placeholder="Type your SMS campaign message..."
            className="h-48 w-full resize-none rounded-xl border border-slate-200 px-4 py-4 text-sm leading-6 outline-none transition placeholder:text-slate-400 focus:border-indigo-400 focus:ring-4 focus:ring-indigo-50" />
          <div className="mt-3 flex items-center justify-between">
            <p className={`text-xs ${overLimit ? 'text-red-600' : 'text-slate-500'}`}>{characterCount} / 1600 characters</p>
            {!strictLength && <p className="text-xs text-amber-700">Longer messages may use additional SMS segments and increase costs.</p>}
          </div>
          {overLimit && <p className="mt-2 text-xs font-medium text-red-600">Please keep the message within 1600 characters.</p>}

          <div className="mt-6 flex flex-wrap items-center justify-between gap-4 border-t border-slate-100 pt-5">
            <Toggle checked={strictLength} onChange={setStrictLength} label="Strict SMS Length Limit"
              description="Limit messages to a maximum of 1600 characters." />
            <div className="flex gap-3">
              <button type="button" onClick={() => setModalOpen(true)}
                className="flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 shadow-sm hover:border-indigo-200 hover:text-indigo-700">
                <Sparkles className="h-4 w-4" /> AI Content Generator
              </button>
              <button type="button" onClick={submitCampaign} disabled={!message.trim() || overLimit}
                className="flex items-center gap-2 rounded-lg bg-indigo-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm hover:bg-indigo-700 disabled:cursor-not-allowed disabled:bg-slate-300">
                <Send className="h-4 w-4" /> Submit Campaign
              </button>
            </div>
          </div>
        </section>
      </main>

      {modalOpen && (
        <div className="fixed inset-0 z-40 flex items-center justify-center bg-slate-950/35 p-4 backdrop-blur-[2px]" onMouseDown={(e) => e.target === e.currentTarget && closeModal()}>
          <div className="max-h-[92vh] w-full max-w-3xl overflow-y-auto rounded-2xl bg-white shadow-2xl">
            <div className="sticky top-0 z-10 flex items-start justify-between border-b border-slate-100 bg-white px-6 py-5">
              <div>
                <h2 className="text-xl font-bold text-slate-900">AI Content Generator</h2>
                <p className="mt-1 text-sm text-slate-500">Generate engaging SMS campaign messages using AI. Customize the campaign type, tone, length, and emoji preferences.</p>
              </div>
              <button aria-label="Close" onClick={closeModal} className="ml-4 rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-700"><X className="h-5 w-5" /></button>
            </div>

            <div className="space-y-5 px-6 py-5">
              <div>
                <label className="mb-2 block text-sm font-semibold text-slate-800">Campaign prompt</label>
                <textarea value={prompt} onChange={(e) => setPrompt(e.target.value)} placeholder="Create a promotional SMS for Black Friday offering 25% off interior painting services. Encourage customers to book now."
                  className="h-28 w-full resize-none rounded-xl border border-slate-200 px-4 py-3 text-sm leading-6 outline-none focus:border-indigo-400 focus:ring-4 focus:ring-indigo-50" />
              </div>
              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <label className="mb-2 block text-sm font-semibold text-slate-800">Campaign type</label>
                  <select value={campaignType} onChange={(e) => setCampaignType(e.target.value)} className="h-11 w-full rounded-lg border border-slate-200 bg-white px-3 text-sm outline-none focus:border-indigo-400">
                    {campaignTypes.map((item) => <option key={item}>{item}</option>)}
                  </select>
                </div>
                <div>
                  <label className="mb-2 block text-sm font-semibold text-slate-800">Tone</label>
                  <select value={tone} onChange={(e) => setTone(e.target.value)} className="h-11 w-full rounded-lg border border-slate-200 bg-white px-3 text-sm outline-none focus:border-indigo-400">
                    {tones.map((item) => <option key={item}>{item}</option>)}
                  </select>
                </div>
              </div>
              <div className="grid gap-4 rounded-xl border border-slate-200 p-4 sm:grid-cols-2">
                <Toggle checked={strictLength} onChange={setStrictLength} label="Strict SMS Length Limit" description="Limit each generated message to a maximum of 1600 characters." />
                <Toggle checked={includeEmojis} onChange={setIncludeEmojis} label="Include emojis" />
              </div>
              {!strictLength && <p className="rounded-lg border border-amber-200 bg-amber-50 px-3 py-2 text-xs text-amber-800">Longer messages may use additional SMS segments and increase campaign costs.</p>}
              {error && <div className="flex items-start gap-2 rounded-lg border border-red-200 bg-red-50 px-3 py-2.5 text-sm text-red-700"><AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />{error}</div>}

              <button type="button" onClick={generate} disabled={generating}
                className="flex w-full items-center justify-center gap-2 rounded-lg bg-indigo-600 py-3 text-sm font-semibold text-white shadow-sm hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-70">
                {generating ? <><span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" /> Generating messages...</> : <><Sparkles className="h-4 w-4" /> Generate 3 Messages</>}
              </button>

              {variants.length === 3 && (
                <div className="grid gap-3">
                  {variants.map((variant) => (
                    <article key={variant.id} className="rounded-xl border border-slate-200 p-4">
                      <div className="mb-2 flex items-center justify-between">
                        <span className="text-xs font-bold uppercase tracking-wide text-indigo-600">Variant {variant.id}</span>
                        <span className="text-xs text-slate-500">{variant.characterCount} characters</span>
                      </div>
                      <p className="text-sm leading-6 text-slate-700">{variant.content}</p>
                      <button type="button" onClick={() => selectVariant(variant.content)}
                        className="mt-3 rounded-lg border border-indigo-200 px-3 py-2 text-xs font-bold text-indigo-700 hover:bg-indigo-50">Select</button>
                    </article>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default App
