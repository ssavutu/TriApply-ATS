(ns triapply-ats.storage.local
  (:require
   [clojure.java.io :as io]
   [clojure.pprint :as pprint]
   [clojure.string :as str])
  (:import
   [java.io File]
   [java.nio.file Files StandardCopyOption]
   [java.time Instant]
   [java.util UUID]))

(defn- upload? [value]
  (and (map? value) (instance? File (:tempfile value))))

(defn- values [value]
  (cond
    (nil? value) []
    (sequential? value) value
    :else [value]))

(defn- safe-filename [filename]
  (let [candidate (some-> filename str io/file .getName)]
    (if (str/blank? candidate)
      "upload"
      candidate)))

(defn- extension [filename]
  (let [name (safe-filename filename)
        index (.lastIndexOf name ".")]
    (if (neg? index)
      ""
      (subs name index))))

(defn- ensure-dir! [^File dir]
  (when-not (.isDirectory dir)
    (when-not (.mkdirs dir)
      (throw (ex-info "Could not create storage directory."
                      {:path (.getAbsolutePath dir)}))))
  dir)

(defn- store-upload! [^File uploads-dir field-name upload]
  (let [upload-id (str (UUID/randomUUID))
        original-name (safe-filename (:filename upload))
        stored-name (str upload-id (extension original-name))
        target (io/file uploads-dir stored-name)]
    (Files/copy (.toPath ^File (:tempfile upload))
                (.toPath target)
                (into-array StandardCopyOption
                            [StandardCopyOption/REPLACE_EXISTING]))
    {:id upload-id
     :field field-name
     :original-filename original-name
     :content-type (:content-type upload)
     :size (:size upload)
     :path (.getPath target)}))

(defn- normalize-value [files uploads-dir field-name value]
  (cond
    (upload? value)
    (let [stored (store-upload! uploads-dir field-name value)]
      [(conj files stored) {:upload-id (:id stored)
                            :filename (:original-filename stored)
                            :content-type (:content-type stored)
                            :size (:size stored)}])

    (sequential? value)
    (reduce
     (fn [[files values] item]
       (let [[files normalized] (normalize-value files uploads-dir field-name item)]
         [files (conj values normalized)]))
     [files []]
     value)

    :else
    [files value]))

(defn persist-submission!
  "Stores multipart application params under storage-root and returns metadata."
  [storage-root params]
  (let [application-id (str (UUID/randomUUID))
        application-dir (ensure-dir! (io/file storage-root "applications" application-id))
        uploads-dir (ensure-dir! (io/file application-dir "uploads"))]
    (let [[files fields]
          (reduce-kv
           (fn [[files fields] field-name value]
             (let [[files normalized] (normalize-value files uploads-dir field-name value)]
               [files (assoc fields field-name normalized)]))
           [[] {}]
           params)
          submission {:id application-id
                      :submitted-at (str (Instant/now))
                      :fields fields
                      :files files}]
      (spit (io/file application-dir "submission.edn")
            (with-out-str (pprint/pprint submission)))
      submission)))
