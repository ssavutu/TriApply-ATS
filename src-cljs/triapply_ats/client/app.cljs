(ns triapply-ats.client.app
  (:require
   [cljs.reader :as reader]
   [clojure.string :as str]
   [reagent.core :as r]
   [reagent.dom.client :as rdom]))

(defonce applications-state
  (r/atom {:loading? true
           :items []
           :error nil}))

(def time-formatter
  (js/Intl.DateTimeFormat. js/undefined #js {:hour "numeric"
                                             :minute "2-digit"}))

(def date-formatter
  (js/Intl.DateTimeFormat. js/undefined #js {:month "short"
                                             :day "numeric"
                                             :year "numeric"}))

(defn- normalize-instant [value]
  (some-> value
          str
          (str/replace #"\.(\d{3})\d*(Z|[+-]\d{2}:\d{2})$" ".$1$2")))

(defn- valid-date? [date]
  (not (js/isNaN (.getTime date))))

(defn- days-ago [days]
  (let [date (js/Date.)]
    (.setDate date (- (.getDate date) days))
    date))

(defn- same-local-day? [a b]
  (= (.toDateString a) (.toDateString b)))

(defn natural-date [value]
  (let [normalized (normalize-instant value)
        date (js/Date. normalized)]
    (if-not (valid-date? date)
      (or value "")
      (let [time (.format time-formatter date)]
        (cond
          (same-local-day? date (js/Date.))
          (str "Today at " time)

          (same-local-day? date (days-ago 1))
          (str "Yesterday at " time)

          :else
          (str (.format date-formatter date) " at " time))))))

(defn load-applications! []
  (swap! applications-state assoc :loading? true :error nil)
  (-> (js/fetch "/api/v1/reviewer/applications")
      (.then (fn [response]
               (if (.-ok response)
                 (.text response)
                 (throw (js/Error. "Applications could not be loaded.")))))
      (.then (fn [body]
               (let [parsed (reader/read-string body)]
                 (reset! applications-state
                         {:loading? false
                          :items (vec (:applications parsed))
                          :error nil}))))
      (.catch (fn [error]
                (reset! applications-state
                        {:loading? false
                         :items []
                         :error (.-message error)})))))

(defn stat-card [{:keys [label value]}]
  [:section {:class "rounded border border-slate-200 bg-white p-4"}
   [:div {:class "text-sm text-slate-500"} label]
   [:div {:class "mt-2 text-2xl font-semibold text-slate-950"} value]])

(defn applications-table [{:keys [loading? items error]}]
  [:section {:class "rounded border border-slate-200 bg-white"}
   [:div {:class "border-b border-slate-200 px-4 py-3"}
    [:h2 {:class "text-base font-semibold text-slate-950"} "Applications"]]
   (cond
     loading?
     [:div {:class "p-4 text-sm text-slate-500"} "Loading applications..."]

     error
     [:div {:class "p-4 text-sm text-red-700"} error]

     (empty? items)
     [:div {:class "p-4 text-sm text-slate-500"} "No applications have been stored yet."]

     :else
     [:table {:class "w-full border-collapse text-left text-sm"}
      [:thead {:class "bg-slate-50 text-slate-600"}
       [:tr
        [:th {:class "px-4 py-3 font-medium"} "Applicant"]
        [:th {:class "px-4 py-3 font-medium"} "Sections"]
        [:th {:class "px-4 py-3 font-medium"} "Files"]
        [:th {:class "px-4 py-3 font-medium"} "Status"]
        [:th {:class "px-4 py-3 font-medium"} "Submitted"]]]
      [:tbody
       (for [{:keys [id name email sections status submitted-at file-count]} items]
         ^{:key id}
         [:tr {:class "border-t border-slate-200"}
          [:td {:class "px-4 py-3"}
           [:div {:class "font-medium text-slate-950"} name]
           [:div {:class "text-slate-500"} email]]
          [:td {:class "px-4 py-3 text-slate-700"} (str/join ", " sections)]
          [:td {:class "px-4 py-3 text-slate-700"} file-count]
          [:td {:class "px-4 py-3 text-slate-700"} status]
          [:td {:class "px-4 py-3 text-slate-700"
                :title submitted-at}
           (natural-date submitted-at)]])]])])

(defn resume-panel []
  [:aside {:class "rounded border border-slate-200 bg-white p-4"}
   [:h2 {:class "text-base font-semibold text-slate-950"} "Resume"]
   [:div {:class "mt-4 rounded border border-dashed border-slate-300 p-4 text-sm text-slate-500"}
    "Select an application to preview parsed resume text and download the original file."]])

(defn app []
  (let [{:keys [items] :as state} @applications-state
        file-count (reduce + (map #(or (:file-count %) 0) items))]
    [:main {:class "min-h-screen bg-slate-100 p-6 font-sans"}
     [:div {:class "mx-auto max-w-6xl"}
      [:header {:class "mb-6 flex items-center justify-between"}
       [:div
        [:h1 {:class "text-2xl font-semibold text-slate-950"} "TriApply ATS"]
        [:p {:class "mt-1 text-sm text-slate-600"} "Reviewer workspace scaffold"]]
       [:button {:class "rounded bg-slate-950 px-4 py-2 text-sm font-medium text-white"
                 :type "button"
                 :on-click load-applications!}
        "Refresh"]]
      [:div {:class "grid gap-4 sm:grid-cols-3"}
       [stat-card {:label "Submitted" :value (count items)}]
       [stat-card {:label "Needs review" :value (count items)}]
       [stat-card {:label "Stored files" :value file-count}]]
      [:div {:class "mt-6 grid gap-6 lg:grid-cols-[1fr_320px]"}
       [applications-table state]
       [resume-panel]]]]))

(defonce root (atom nil))

(defn mount! []
  (when-let [element (.getElementById js/document "app")]
    (reset! root (rdom/create-root element))
    (rdom/render @root [app])))

(defn init []
  (load-applications!)
  (mount!))
