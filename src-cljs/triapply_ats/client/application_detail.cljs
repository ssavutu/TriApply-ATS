(ns triapply-ats.client.application-detail
  (:require
   [clojure.string :as str]))

(defn application-detail [{:keys [application files on-back]}]
  [:section {:class "rounded border border-slate-200 bg-white"}
   [:div {:class "flex items-center justify-between border-b border-slate-200 px-4 py-3"}
    [:div
     [:h2 {:class "text-base font-semibold text-slate-950"} "Application detail"]
     (when application
       [:p {:class "mt-1 text-sm text-slate-500"} (:id application)])]
    [:button {:class "rounded border border-slate-300 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              :type "button"
              :on-click on-back}
     "Back"]]
   (if application
     [:div {:class "grid gap-6 p-4 text-sm lg:grid-cols-[1fr_360px]"}
      [:div {:class "space-y-4"}
       [:section {:class "rounded border border-slate-200 p-4"}
        [:h3 {:class "font-medium text-slate-950"} "Applicant"]
        [:dl {:class "mt-3 grid gap-3 sm:grid-cols-2"}
         [:div
          [:dt {:class "text-slate-500"} "Name"]
          [:dd {:class "mt-1 text-slate-950"} (:name application)]]
         [:div
          [:dt {:class "text-slate-500"} "Email"]
          [:dd {:class "mt-1 text-slate-950"} (:email application)]]
         [:div
          [:dt {:class "text-slate-500"} "Status"]
          [:dd {:class "mt-1 text-slate-950"} (:status application)]]
         [:div
          [:dt {:class "text-slate-500"} "Sections"]
          [:dd {:class "mt-1 text-slate-950"} (str/join ", " (:sections application))]]
         [:div
          [:dt {:class "text-slate-500"} "Sections"]
          [:dd {:class "mt-1 text-slate-950"} (:major application)]]]]
       [:section {:class "rounded border border-dashed border-slate-300 p-4 text-slate-500"}
        "Detail view scaffold. Full answers, resume parsing, and file actions will live here."]]
      [:aside {:class "rounded border border-slate-200 p-4"}
       [:h3 {:class "font-medium text-slate-950"} "Files passed to detail view"]
       (if (seq files)
         [:ul {:class "mt-3 space-y-2"}
          (for [{:keys [id original-filename content-type size]} files]
            ^{:key id}
            [:li {:class "rounded border border-slate-200 p-2"}
             [:div {:class "font-medium text-slate-800"} original-filename]
             [:div {:class "text-xs text-slate-500"} (str content-type " · " size " bytes")]])]
         [:div {:class "mt-3 text-slate-500"} "No uploaded files were stored."])]]
     [:div {:class "p-4"}
      [:div {:class "rounded border border-dashed border-slate-300 p-4 text-sm text-slate-500"}
       "Application was not found."]])])
