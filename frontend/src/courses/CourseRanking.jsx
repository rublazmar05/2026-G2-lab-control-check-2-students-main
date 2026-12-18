import React, { useEffect, useState } from "react";
import { getCourseRanking } from "../services/courses";
import RankingTable from "./RankingTable";

export default function CourseRanking({ courseId }) {
    const [ranking, setRanking] = useState([]);

    useEffect(() => {
        getCourseRanking(courseId)
            .then((data) => setRanking(data ?? []))
            .catch(() => setRanking([]));
    }, [courseId]);

    if (ranking.length === 0) return <h1>NO RANKING</h1>;
    return <RankingTable ranking={ranking} />;
}
