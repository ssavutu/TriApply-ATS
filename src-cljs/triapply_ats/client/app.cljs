(ns triapply-ats.client.app
  (:require
   [clojure.string :as str]
   [reagent.dom.client :as rdom]))

(def sample-applications
  [{:id "app-001"
    :name "Jane Doe"
    :email "jane@drexel.edu"
    :sections ["IT Team" "Business and Marketing"]
    :status "Submitted"
    :submitted-at "2026-07-07"}
   {:id "app-002"
    :name "Sam Rivera"
    :email "sam@drexel.edu"
    :sections ["Copy Editing"]
    :status "Needs review"
    :submitted-at "2026-07-07"}])

(defn stat-card [{:keys [label value]}]
  [:section {:class "rounded border border-slate-200 bg-white p-4"}
   [:div {:class "text-sm text-slate-500"} label]
   [:div {:class "mt-2 text-2xl font-semibold text-slate-950"} value]])

(defn applications-table []
  [:section {:class "rounded border border-slate-200 bg-white"}
   [:div {:class "border-b border-slate-200 px-4 py-3"}
    [:h2 {:class "text-base font-semibold text-slate-950"} "Applications"]]
   [:table {:class "w-full border-collapse text-left text-sm"}
    [:thead {:class "bg-slate-50 text-slate-600"}
     [:tr
      [:th {:class "px-4 py-3 font-medium"} "Applicant"]
      [:th {:class "px-4 py-3 font-medium"} "Sections"]
      [:th {:class "px-4 py-3 font-medium"} "Status"]
      [:th {:class "px-4 py-3 font-medium"} "Submitted"]]]
    [:tbody
     (for [{:keys [id name email sections status submitted-at]} sample-applications]
       ^{:key id}
       [:tr {:class "border-t border-slate-200"}
        [:td {:class "px-4 py-3"}
         [:div {:class "font-medium text-slate-950"} name]
         [:div {:class "text-slate-500"} email]]
        [:td {:class "px-4 py-3 text-slate-700"} (str/join ", " sections)]
        [:td {:class "px-4 py-3 text-slate-700"} status]
        [:td {:class "px-4 py-3 text-slate-700"} submitted-at]])]]])

(defn resume-panel []
  [:aside {:class "rounded border border-slate-200 bg-white p-4"}
   [:h2 {:class "text-base font-semibold text-slate-950"} "Resume"]
   [:div {:class "mt-4 rounded border border-dashed border-slate-300 p-4 text-sm text-slate-500"}
    "Select an application to preview parsed resume text and download the original file."]])

(defn app []
  [:main {:class "min-h-screen bg-slate-100 p-6 font-sans"}
   [:div {:class "mx-auto max-w-6xl"}
    [:header {:class "mb-6 flex items-center justify-between"}
     [:div
      [:h1 {:class "text-2xl font-semibold text-slate-950"} "TriApply ATS"]
      [:p {:class "mt-1 text-sm text-slate-600"} "Reviewer workspace scaffold"]]
     [:button {:class "rounded bg-slate-950 px-4 py-2 text-sm font-medium text-white"}
      "Refresh"]]
    [:div {:class "grid gap-4 sm:grid-cols-3"}
     [stat-card {:label "Submitted" :value "2"}]
     [stat-card {:label "Needs review" :value "1"}]
     [stat-card {:label "Resume files" :value "2"}]]
    [:div {:class "mt-6 grid gap-6 lg:grid-cols-[1fr_320px]"}
     [applications-table]
     [resume-panel]]]])

(defonce root (atom nil))

(defn mount! []
  (when-let [element (.getElementById js/document "app")]
    (reset! root (rdom/create-root element))
    (.render @root [app])))

(defn init []
  (mount!))
