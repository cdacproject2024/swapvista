import React, { useState, useEffect } from "react"
import { useParams } from "react-router-dom"
import axiosClient from "../api/axiosClient"
import ProductCard from "../ProductComponent/ProductCard"
import Carousel from "./Carousel"
import Footer from "../NavbarComponent/Footer"

const HomePage = () => {
  const { categoryId } = useParams()
  const [products, setProducts] = useState([])
  const [searchText, setSearchText] = useState("")
  const [tempSearchText, setTempSearchText] = useState("")
  const [sortOption, setSortOption] = useState("id:desc")
  const [minPrice, setMinPrice] = useState("")
  const [maxPrice, setMaxPrice] = useState("")
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [hasNext, setHasNext] = useState(false)
  const [hasPrevious, setHasPrevious] = useState(false)

  useEffect(() => {
    setPage(0)
  }, [categoryId, searchText, sortOption, minPrice, maxPrice])

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [sortBy, sortDir] = sortOption.split(":")
        const params = {
          page,
          size: 8,
          sortBy,
          sortDir,
          status: "Available",
        }
        if (categoryId) params.categoryId = categoryId
        if (searchText.trim()) params.search = searchText.trim()
        if (minPrice !== "") params.minPrice = minPrice
        if (maxPrice !== "") params.maxPrice = maxPrice

        const response = await axiosClient.get("/api/product/browse", { params })
        const data = response.data
        if (data) {
          setProducts(data.products || [])
          setTotalPages(data.totalPages || 0)
          setTotalElements(data.totalElements || 0)
          setHasNext(Boolean(data.hasNext))
          setHasPrevious(Boolean(data.hasPrevious))
        }
      } catch (error) {
        console.error("Error fetching products:", error)
      }
    }

    fetchData()
  }, [categoryId, searchText, sortOption, minPrice, maxPrice, page])

  const searchProducts = (e) => {
    e.preventDefault()
    setSearchText(tempSearchText)
  }

  const clearFilters = () => {
    setTempSearchText("")
    setSearchText("")
    setMinPrice("")
    setMaxPrice("")
    setSortOption("id:desc")
    setPage(0)
  }

  return (
    <div className="container-fluid mb-2">
      <Carousel />

      <div className="container mt-4">
        <form className="row g-2 align-items-center justify-content-center" onSubmit={searchProducts}>
          <div className="col-md-4">
            <input
              type="text"
              className="form-control"
              placeholder="Search products by name or description..."
              onChange={(e) => setTempSearchText(e.target.value)}
              value={tempSearchText}
            />
          </div>
          <div className="col-md-2">
            <input
              type="number"
              className="form-control"
              placeholder="Min ₹"
              min="0"
              value={minPrice}
              onChange={(e) => setMinPrice(e.target.value)}
            />
          </div>
          <div className="col-md-2">
            <input
              type="number"
              className="form-control"
              placeholder="Max ₹"
              min="0"
              value={maxPrice}
              onChange={(e) => setMaxPrice(e.target.value)}
            />
          </div>
          <div className="col-md-2">
            <select
              className="form-select"
              value={sortOption}
              onChange={(e) => setSortOption(e.target.value)}>
              <option value="id:desc">Newest First</option>
              <option value="endDate:asc">Ending Soonest</option>
              <option value="price:asc">Price: Low to High</option>
              <option value="price:desc">Price: High to Low</option>
            </select>
          </div>
          <div className="col-auto">
            <button type="submit" className="btn bg-color custom-bg-text">
              Search
            </button>
          </div>
          <div className="col-auto">
            <button type="button" className="btn btn-outline-secondary" onClick={clearFilters}>
              Reset
            </button>
          </div>
        </form>
      </div>

      <div className="col-md-12 mt-4 mb-4">
        <div className="d-flex justify-content-between align-items-center px-3 mb-2">
          <span className="text-muted">
            Showing {products.length} of {totalElements} active auctions
          </span>
          {totalPages > 0 && (
            <span className="text-muted">
              Page {page + 1} of {totalPages}
            </span>
          )}
        </div>

        <div className="row row-cols-1 row-cols-md-4 g-9">
          {products.length === 0 ? (
            <div className="col-12 text-center py-5 text-muted">
              <h5>No matching auctions found.</h5>
            </div>
          ) : (
            products.map((product) => (
              <ProductCard item={product} key={product.id} />
            ))
          )}
        </div>

        {totalPages > 1 && (
          <div className="d-flex justify-content-center align-items-center gap-3 mt-4">
            <button
              className="btn btn-outline-dark"
              disabled={!hasPrevious}
              onClick={() => setPage((p) => Math.max(0, p - 1))}>
              Previous
            </button>
            <span className="fw-bold">
              Page {page + 1} of {totalPages}
            </span>
            <button
              className="btn btn-outline-dark"
              disabled={!hasNext}
              onClick={() => setPage((p) => p + 1)}>
              Next
            </button>
          </div>
        )}
      </div>

      <Footer />
    </div>
  )
}

export default HomePage
